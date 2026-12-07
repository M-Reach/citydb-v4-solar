CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.roofsurface_pointgrid(grid_constant int, off_set double precision, srid int, tileid int, calcgmlid varchar[]) RETURNS void AS $$
BEGIN
--------------------------------------------------------------------------------------------------------------------------------------------------
--JOIN BETWEEN surface_geometry AND thematic_surface
DROP TABLE IF EXISTS $$$SCHEMA$$$.roofsurface;
CREATE TABLE $$$SCHEMA$$$.roofsurface AS
(SELECT
  (ST_DUMPRINGS(sg.geometry)).path[1] path,
  (ST_DUMPRINGS(sg.geometry)).geom geometry,
  sg.geometry orig_geometry,
  b.building_root_id building_id,
  sg.root_id,
  sg.parent_id,
  ts.id thematic_id,
  ts.objectclass_id,
  sg.id surface_id
FROM
  thematic_surface ts,
  surface_geometry sg,
  building b,
  cityobject co,
  sunpot.tile_building tb,
  $$$SCHEMA$$$.tilingbboxes t
WHERE
    co.gmlid IN(SELECT UNNEST(calcgmlid))
	AND sg.parent_id IS NOT NULL
	AND tb.tile_id = tileid
	AND t.id = tileid
	AND t.surfacegeom && ST_Centroid(sg.geometry)
	AND ts.objectclass_id = 33
	AND co.id = b.building_root_id
	AND b.id = ts.building_id
	AND ts.lod2_multi_surface_id = sg.root_id
	AND tb.building_root_id = b.building_root_id
);

-----------------------------------------------------------------------------
ALTER TABLE $$$SCHEMA$$$.roofsurface
ADD inclination real,
ADD aspect real,
ADD area real,
ADD flatroof boolean,
ADD midpoint_x real,
ADD midpoint_y real,
ADD direction real,
ADD exterior_ring geometry;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--REMOVE INTERIOR POLYGON RING(S)
DELETE FROM $$$SCHEMA$$$.roofsurface WHERE path > 0;
--------------------------------------------------------------------------------------------------------------------------------------------------
--CALCULATIONS
-----------------------------------------------------------------------------
-- CALCULATE NORMAL VECTOR, ASPECT AND SLOPE FOR EACH SURFACE
DROP TABLE IF EXISTS $$$SCHEMA$$$.normalen;
CREATE TABLE $$$SCHEMA$$$.normalen (surface_id bigint, hx double precision, hy double precision, hz double precision);
-----------------------------------------------------------------------------


  ------------------------------------------------------------
  --CALL FUNCTION normalvector (CALCULATION OF NORMAL VECTOR--
  PERFORM $$$SCHEMA$$$.normalvector(surface_id, geometry) FROM $$$SCHEMA$$$.roofsurface;
  ------------------------------------------------------------

-----------------------------------------------------------------------------
-- ADD CALCULATED ASPECT AND SLOPE VALUES TO EACH SURFACE
WITH temp_val (id, asp, slo) AS
(SELECT surface_id, atan2(hx,hy), pi()/2.0 + atan2(hz,(sqrt(hx*hx+hy*hy))) FROM $$$SCHEMA$$$.normalen)
UPDATE $$$SCHEMA$$$.roofsurface
SET aspect = asp, inclination = slo FROM temp_val WHERE surface_id = id;
-----------------------------------------------------------------------------
-----------------------------------------------------------------------------
UPDATE $$$SCHEMA$$$.roofsurface
SET aspect = aspect + pi();
UPDATE $$$SCHEMA$$$.roofsurface
SET inclination = inclination - pi() WHERE inclination > pi()/2;
UPDATE $$$SCHEMA$$$.roofsurface
SET aspect = 0 WHERE inclination = 0;
UPDATE $$$SCHEMA$$$.roofsurface
SET flatroof = true WHERE aspect = 0;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
--DETERMINE CENTERPOINT OF POLYGON, EXTRANCT X- AND Y-COORDINATES
WITH val (id, x, y) AS (SELECT surface_id, ST_X(ST_Centroid(geometry)), ST_Y(ST_Centroid(geometry)) FROM $$$SCHEMA$$$.roofsurface)
UPDATE $$$SCHEMA$$$.roofsurface
SET midpoint_x = x, midpoint_y = y FROM val WHERE surface_id = id;
ALTER TABLE $$$SCHEMA$$$.roofsurface ALTER midpoint_x TYPE float USING midpoint_x::float;
ALTER TABLE $$$SCHEMA$$$.roofsurface ALTER midpoint_y TYPE float USING midpoint_y::float;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--ROTATE SURFACES TO X-Y PLANE
-----------------------------------------------------------------------------
--ROTATE SLOPED POLYGONS X-Y PLANE AND PARALLEL TO Y- AND X-AXIS
UPDATE $$$SCHEMA$$$.roofsurface
SET geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y),
orig_geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y);
-----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --CALCULATE POLYGON AREA
  WITH val (id, are) AS (SELECT surface_id, ST_AREA(orig_geometry) FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.roofsurface
  SET area = are FROM val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT BOUNDINGBOX (2D) COORDINATES FOR EACH ROOFSURFACE
  DROP TABLE IF EXISTS $$$SCHEMA$$$.bbox_roof;
  CREATE TABLE $$$SCHEMA$$$.bbox_roof AS
  (SELECT surface_id,
  ST_X(ST_POINTN(val.lines, val.index)) AS x,
  ST_Y(ST_POINTN(val.lines, val.index)) AS y
  FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
      FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
        FROM (SELECT ST_BOUNDARY((ST_DUMP(bbox.ge)).geom) AS geometr, surface_id
          FROM (SELECT ST_ENVELOPE(geometry) AS ge, surface_id AS surface_id
            FROM $$$SCHEMA$$$.roofsurface
        ) AS bbox
      ) AS polygon
    ) AS lines
  ) AS val
  );
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.bbox_roof
  ADD orig_geo geometry,
  ADD ind SERIAL NOT NULL,
  ADD valu int,
  ADD x_min double precision,
  ADD y_min double precision,
  ADD x_max double precision,
  ADD y_max double precision,
  ADD z double precision,
  ADD aspect double precision,
  ADD point_generated boolean default false;
  -----------------------------------------------------------------------------
  WITH temp_val (id, asp) AS
    (SELECT surface_id, aspect FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET aspect = asp FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT POLYGON HEIGHT
  WITH temp_val (id, height) AS
    (SELECT surface_id, ST_Z(ST_POINTN(val.lines, val.index))
      FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
        FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
          FROM (SELECT ST_BOUNDARY((ST_DUMP(geometry)).geom) AS geometr, surface_id
            FROM $$$SCHEMA$$$.roofsurface
        ) AS polygon
      ) AS lines
    ) AS val)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET z = height FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --EXTRACT BOUNDING BOX COORDINATES
  WITH temp_val (id, xmi, xma, ymi, yma) AS
    (SELECT surface_id, min(x), max(x), min(y), max(y) FROM $$$SCHEMA$$$.bbox_roof GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET x_min = xmi, x_max = xma, y_min = ymi, y_max = yma FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  DROP TABLE IF EXISTS $$$SCHEMA$$$.point_grid_roof;
  CREATE TABLE $$$SCHEMA$$$.point_grid_roof (surface_id bigint);
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'point_grid_roof', 'geometry', 0, 'GEOMETRY', 3, true);
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'bbox_roof', 'geometry', 0, 'GEOMETRY', 3, true);
  WITH temp_val (id, geo, ori_g) AS
    (SELECT surface_id, geometry, orig_geometry FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET geometry = geo, orig_geo = ori_g FROM temp_val WHERE surface_id = id;
  WITH temp_val (id,min_ind) AS
    (SELECT surface_id, min(ind) FROM $$$SCHEMA$$$.bbox_roof GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET valu = min_ind FROM temp_val WHERE surface_id = id;

  DELETE FROM $$$SCHEMA$$$.bbox_roof WHERE ind != valu;
  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.point_grid_roof
  ADD i int,
  ADD j int,
  ADD imax int,
  ADD jmax int,
  ADD geom_texture geometry;
    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION roof_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.roof_points(geometry, orig_geo, surface_id, x_min, y_min, x_max, y_max, grid_constant, z, off_set, srid) FROM $$$SCHEMA$$$.bbox_roof;
    -----------------------------------------------------------------------------------------------------------------
  WITH temp_val (id) AS
    (SELECT DISTINCT surface_id FROM $$$SCHEMA$$$.point_grid_roof WHERE geometry IS NOT NULL)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET point_generated = true FROM temp_val WHERE surface_id = id;

    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION roof_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.roof_points2(orig_geo, surface_id, z, off_set, grid_constant) FROM $$$SCHEMA$$$.bbox_roof WHERE NOT point_generated;
    -----------------------------------------------------------------------------------------------------------------
  -- CALL FUNCTION $$$SCHEMA$$$.texure_param_roof() to store rotated geometry and max/min values of i and j
  -- PERFORM $$$SCHEMA$$$.texture_param_roof(grid_constant);

  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.point_grid_roof
  ADD inclination real,
  ADD aspect real,
  ADD area real,
  ADD midpoint_x real,
  ADD midpoint_y real,
  ADD building_id bigint;
  WITH temp_val (id, slo, asp, mid_x, mid_y, are, bui) AS
    (SELECT surface_id, inclination, aspect, midpoint_x, midpoint_y, area, building_id FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.point_grid_roof
  SET inclination = slo, aspect = asp, midpoint_x = mid_x, midpoint_y = mid_y, area = are, building_id = bui FROM temp_val WHERE surface_id = id;
  ALTER TABLE $$$SCHEMA$$$.point_grid_roof
  ADD rp_id SERIAL NOT NULL;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --ROTATE POLYGONS AND POINT GRIDS TO ORIGINAL POSITION
  UPDATE $$$SCHEMA$$$.roofsurface
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y),
  orig_geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
  UPDATE $$$SCHEMA$$$.point_grid_roof
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.roofpoint;
CREATE TABLE $$$SCHEMA$$$.roofpoint AS
  (SELECT surface_id, i, j,imax, jmax,geom_texture, inclination, aspect, (ST_DUMP(geometry)).geom AS geometry, area, building_id FROM $$$SCHEMA$$$.point_grid_roof);
ALTER TABLE $$$SCHEMA$$$.roofpoint
ADD rp_id bigint NOT NULL DEFAULT nextval('sunpot.roofpoint_rp_id_seq'::regclass),
ADD x double precision,
ADD y double precision,
ADD z double precision;
WITH temp_val (id, are) AS
(SELECT surface_id, area/cou FROM
  (SELECT count(rp_id) AS cou, max(area) AS area, surface_id AS surface_id
    FROM $$$SCHEMA$$$.roofpoint group by surface_id order by surface_id) AS va)
UPDATE $$$SCHEMA$$$.roofpoint
SET area = are FROM temp_val WHERE surface_id = id;
UPDATE $$$SCHEMA$$$.roofpoint
SET x = ST_X(geometry), y = ST_Y(geometry), z = ST_Z(geometry);
--------------------------------------------------------------------------------------------------------------------------------------------------
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.roofsurface_pointgrid(grid_constant int, off_set double precision, srid int, tileid int ) RETURNS void AS $$
BEGIN
--------------------------------------------------------------------------------------------------------------------------------------------------
--JOIN BETWEEN surface_geometry AND thematic_surface
DROP TABLE IF EXISTS $$$SCHEMA$$$.roofsurface;
CREATE TABLE $$$SCHEMA$$$.roofsurface AS
(SELECT
  (ST_DUMPRINGS(sg.geometry)).path[1] path,
  (ST_DUMPRINGS(sg.geometry)).geom geometry,
  sg.geometry orig_geometry,
  b.building_root_id building_id,
  sg.root_id,
  sg.parent_id,
  ts.id thematic_id,
  ts.objectclass_id,
  sg.id surface_id
FROM
  thematic_surface ts,
  surface_geometry sg,
  building b,
  cityobject co,
  sunpot.tile_building tb,
  $$$SCHEMA$$$.tilingbboxes t
WHERE
    sg.parent_id IS NOT NULL
	AND tb.tile_id = tileid
	AND t.id = tileid
	AND t.surfacegeom && ST_Centroid(sg.geometry)
	AND ts.objectclass_id = 33
	AND co.id = b.building_root_id
	AND b.id = ts.building_id
	AND ts.lod2_multi_surface_id = sg.root_id
	AND tb.building_root_id = b.building_root_id
);
-----------------------------------------------------------------------------
ALTER TABLE $$$SCHEMA$$$.roofsurface
ADD inclination real,
ADD aspect real,
ADD area real,
ADD flatroof boolean,
ADD midpoint_x real,
ADD midpoint_y real,
ADD direction real,
ADD exterior_ring geometry;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--REMOVE INTERIOR POLYGON RING(S)
DELETE FROM $$$SCHEMA$$$.roofsurface WHERE path > 0;
--------------------------------------------------------------------------------------------------------------------------------------------------
--CALCULATIONS
-----------------------------------------------------------------------------
-- CALCULATE NORMAL VECTOR, ASPECT AND SLOPE FOR EACH SURFACE
DROP TABLE IF EXISTS $$$SCHEMA$$$.normalen;
CREATE TABLE $$$SCHEMA$$$.normalen (surface_id bigint, hx double precision, hy double precision, hz double precision);
-----------------------------------------------------------------------------


  ------------------------------------------------------------
  --CALL FUNCTION normalvector (CALCULATION OF NORMAL VECTOR--
  PERFORM $$$SCHEMA$$$.normalvector(surface_id, geometry) FROM $$$SCHEMA$$$.roofsurface;
  ------------------------------------------------------------

-----------------------------------------------------------------------------
-- ADD CALCULATED ASPECT AND SLOPE VALUES TO EACH SURFACE
WITH temp_val (id, asp, slo) AS
(SELECT surface_id, atan2(hx,hy), pi()/2.0 + atan2(hz,(sqrt(hx*hx+hy*hy))) FROM $$$SCHEMA$$$.normalen)
UPDATE $$$SCHEMA$$$.roofsurface
SET aspect = asp, inclination = slo FROM temp_val WHERE surface_id = id;
-----------------------------------------------------------------------------
-----------------------------------------------------------------------------
UPDATE $$$SCHEMA$$$.roofsurface
SET aspect = aspect + pi();
UPDATE $$$SCHEMA$$$.roofsurface
SET inclination = inclination - pi() WHERE inclination > pi()/2;
UPDATE $$$SCHEMA$$$.roofsurface
SET aspect = 0 WHERE inclination = 0;
UPDATE $$$SCHEMA$$$.roofsurface
SET flatroof = true WHERE aspect = 0;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
--DETERMINE CENTERPOINT OF POLYGON, EXTRANCT X- AND Y-COORDINATES
WITH val (id, x, y) AS (SELECT surface_id, ST_X(ST_Centroid(geometry)), ST_Y(ST_Centroid(geometry)) FROM $$$SCHEMA$$$.roofsurface)
UPDATE $$$SCHEMA$$$.roofsurface
SET midpoint_x = x, midpoint_y = y FROM val WHERE surface_id = id;
ALTER TABLE $$$SCHEMA$$$.roofsurface ALTER midpoint_x TYPE float USING midpoint_x::float;
ALTER TABLE $$$SCHEMA$$$.roofsurface ALTER midpoint_y TYPE float USING midpoint_y::float;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--ROTATE SURFACES TO X-Y PLANE
-----------------------------------------------------------------------------
--ROTATE SLOPED POLYGONS X-Y PLANE AND PARALLEL TO Y- AND X-AXIS
UPDATE $$$SCHEMA$$$.roofsurface
SET geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y),
orig_geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y);
-----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --CALCULATE POLYGON AREA
  WITH val (id, are) AS (SELECT surface_id, ST_AREA(orig_geometry) FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.roofsurface
  SET area = are FROM val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT BOUNDINGBOX (2D) COORDINATES FOR EACH ROOFSURFACE
  DROP TABLE IF EXISTS $$$SCHEMA$$$.bbox_roof;
  CREATE TABLE $$$SCHEMA$$$.bbox_roof AS
  (SELECT surface_id,
  ST_X(ST_POINTN(val.lines, val.index)) AS x,
  ST_Y(ST_POINTN(val.lines, val.index)) AS y
  FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
      FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
        FROM (SELECT ST_BOUNDARY((ST_DUMP(bbox.ge)).geom) AS geometr, surface_id
          FROM (SELECT ST_ENVELOPE(geometry) AS ge, surface_id AS surface_id
            FROM $$$SCHEMA$$$.roofsurface
        ) AS bbox
      ) AS polygon
    ) AS lines
  ) AS val
  );
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.bbox_roof
  ADD orig_geo geometry,
  ADD ind SERIAL NOT NULL,
  ADD valu int,
  ADD x_min double precision,
  ADD y_min double precision,
  ADD x_max double precision,
  ADD y_max double precision,
  ADD z double precision,
  ADD aspect double precision,
  ADD point_generated boolean default false;
  -----------------------------------------------------------------------------
  WITH temp_val (id, asp) AS
    (SELECT surface_id, aspect FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET aspect = asp FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT POLYGON HEIGHT
  WITH temp_val (id, height) AS
    (SELECT surface_id, ST_Z(ST_POINTN(val.lines, val.index))
      FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
        FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
          FROM (SELECT ST_BOUNDARY((ST_DUMP(geometry)).geom) AS geometr, surface_id
            FROM $$$SCHEMA$$$.roofsurface
        ) AS polygon
      ) AS lines
    ) AS val)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET z = height FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --EXTRACT BOUNDING BOX COORDINATES
  WITH temp_val (id, xmi, xma, ymi, yma) AS
    (SELECT surface_id, min(x), max(x), min(y), max(y) FROM $$$SCHEMA$$$.bbox_roof GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET x_min = xmi, x_max = xma, y_min = ymi, y_max = yma FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  DROP TABLE IF EXISTS $$$SCHEMA$$$.point_grid_roof;
  CREATE TABLE $$$SCHEMA$$$.point_grid_roof (surface_id bigint);
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'point_grid_roof', 'geometry', 0, 'GEOMETRY', 3, true);
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'bbox_roof', 'geometry', 0, 'GEOMETRY', 3, true);
  WITH temp_val (id, geo, ori_g) AS
    (SELECT surface_id, geometry, orig_geometry FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET geometry = geo, orig_geo = ori_g FROM temp_val WHERE surface_id = id;
  WITH temp_val (id,min_ind) AS
    (SELECT surface_id, min(ind) FROM $$$SCHEMA$$$.bbox_roof GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET valu = min_ind FROM temp_val WHERE surface_id = id;

  DELETE FROM $$$SCHEMA$$$.bbox_roof WHERE ind != valu;
  -----------------------------------------------------------------------------

  ALTER TABLE $$$SCHEMA$$$.point_grid_roof
  ADD i int,
  ADD j int,
  ADD imax int,
  ADD jmax int,
  ADD geom_texture geometry;
    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION roof_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.roof_points(geometry, orig_geo, surface_id, x_min, y_min, x_max, y_max, grid_constant, z, off_set, srid) FROM $$$SCHEMA$$$.bbox_roof;
    -----------------------------------------------------------------------------------------------------------------
  WITH temp_val (id) AS
    (SELECT DISTINCT surface_id FROM $$$SCHEMA$$$.point_grid_roof WHERE geometry IS NOT NULL)
  UPDATE $$$SCHEMA$$$.bbox_roof
  SET point_generated = true FROM temp_val WHERE surface_id = id;

    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION roof_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.roof_points2(orig_geo, surface_id, z, off_set, grid_constant) FROM $$$SCHEMA$$$.bbox_roof WHERE NOT point_generated;
    -----------------------------------------------------------------------------------------------------------------
  -- CALL FUNCTION $$$SCHEMA$$$.texure_param_roof() to store rotated geometry and max/min values of i and j
  -- PERFORM $$$SCHEMA$$$.texture_param_roof(grid_constant);

  ALTER TABLE $$$SCHEMA$$$.point_grid_roof
  ADD inclination real,
  ADD aspect real,
  ADD area real,
  ADD midpoint_x real,
  ADD midpoint_y real,
  ADD building_id bigint;
  WITH temp_val (id, slo, asp, mid_x, mid_y, are, bui) AS
    (SELECT surface_id, inclination, aspect, midpoint_x, midpoint_y, area, building_id FROM $$$SCHEMA$$$.roofsurface)
  UPDATE $$$SCHEMA$$$.point_grid_roof
  SET inclination = slo, aspect = asp, midpoint_x = mid_x, midpoint_y = mid_y, area = are, building_id = bui FROM temp_val WHERE surface_id = id;
  ALTER TABLE $$$SCHEMA$$$.point_grid_roof
  ADD rp_id SERIAL NOT NULL;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --ROTATE POLYGONS AND POINT GRIDS TO ORIGINAL POSITION
  UPDATE $$$SCHEMA$$$.roofsurface
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y),
  orig_geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
  UPDATE $$$SCHEMA$$$.point_grid_roof
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.roofpoint;
CREATE TABLE $$$SCHEMA$$$.roofpoint AS
  (SELECT surface_id, i, j,imax, jmax,geom_texture, inclination, aspect, (ST_DUMP(geometry)).geom AS geometry, area, building_id FROM $$$SCHEMA$$$.point_grid_roof);
ALTER TABLE $$$SCHEMA$$$.roofpoint
ADD rp_id bigint NOT NULL DEFAULT nextval('sunpot.roofpoint_rp_id_seq'::regclass),
ADD x double precision,
ADD y double precision,
ADD z double precision;
WITH temp_val (id, are) AS
(SELECT surface_id, area/cou FROM
  (SELECT count(rp_id) AS cou, max(area) AS area, surface_id AS surface_id
    FROM $$$SCHEMA$$$.roofpoint group by surface_id order by surface_id) AS va)
UPDATE $$$SCHEMA$$$.roofpoint
SET area = are FROM temp_val WHERE surface_id = id;
UPDATE $$$SCHEMA$$$.roofpoint
SET x = ST_X(geometry), y = ST_Y(geometry), z = ST_Z(geometry);
--------------------------------------------------------------------------------------------------------------------------------------------------
END;
$$ LANGUAGE plpgsql;

