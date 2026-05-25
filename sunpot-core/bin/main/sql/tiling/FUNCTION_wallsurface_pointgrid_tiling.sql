CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.wallsurface_pointgrid(grid_constant int, off_set double precision, srid int, tileid int, calcgmlid varchar[]) RETURNS void AS $$
BEGIN
--------------------------------------------------------------------------------------------------------------------------------------------------
--JOIN BETWEEN surface_geometry AND thematic_surface
DROP TABLE IF EXISTS $$$SCHEMA$$$.wallsurface;
CREATE TABLE $$$SCHEMA$$$.wallsurface AS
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
  sunpot.tile_building tb
WHERE
    co.gmlid IN(SELECT UNNEST(calcgmlid))
	AND sg.parent_id IS NOT NULL
	AND tb.tile_id = tileid
	AND ts.objectclass_id = 34
	AND co.id = b.building_root_id
	AND b.id = ts.building_id
	AND ts.lod2_multi_surface_id = sg.root_id
	AND tb.building_root_id = b.building_root_id
);
-----------------------------------------------------------------------------
ALTER TABLE $$$SCHEMA$$$.wallsurface
ADD inclination real,
ADD aspect real,
ADD area real,
ADD midpoint_x real,
ADD midpoint_y real,
ADD direction real,
ADD exterior_ring geometry;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--REMOVE INTERIOR POLYGON RING(S)
DELETE FROM $$$SCHEMA$$$.wallsurface WHERE path > 0;
--------------------------------------------------------------------------------------------------------------------------------------------------
--CALCULATIONS
-----------------------------------------------------------------------------
-- CALCULATE NORMAL VECTOR, ASPECT AND SLOPE FOR EACH SURFACE
DROP TABLE IF EXISTS $$$SCHEMA$$$.normalen;
CREATE TABLE $$$SCHEMA$$$.normalen (surface_id bigint, hx double precision, hy double precision, hz double precision);
-----------------------------------------------------------------------------
  
  --CALL FUNCTION normalvector (CALCULATION OF NORMAL VECTOR--
  PERFORM $$$SCHEMA$$$.normalvector(surface_id, geometry) FROM $$$SCHEMA$$$.wallsurface;
  ------------------------------------------------------------

-----------------------------------------------------------------------------
-- ADD CALCULATED ASPECT AND SLOPE VALUES TO EACH SURFACE
WITH temp_val (id, asp, slo) AS
(SELECT surface_id, atan2(hx,hy), pi()/2.0 + atan2(hz,(sqrt(hx*hx+hy*hy))) FROM $$$SCHEMA$$$.normalen)
UPDATE $$$SCHEMA$$$.wallsurface
SET aspect = asp, inclination = slo FROM temp_val WHERE surface_id = id;
-----------------------------------------------------------------------------
-----------------------------------------------------------------------------
UPDATE $$$SCHEMA$$$.wallsurface
SET aspect = aspect + 2*pi() WHERE aspect < 0;
UPDATE $$$SCHEMA$$$.wallsurface
SET aspect = aspect + pi();
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
--DETERMINE CENTERPOINT OF POLYGON, EXTRACT X- AND Y-COORDINATES
WITH val (id, x, y) AS (SELECT surface_id, ST_X(ST_Centroid(geometry)), ST_Y(ST_Centroid(geometry)) FROM $$$SCHEMA$$$.wallsurface)
UPDATE $$$SCHEMA$$$.wallsurface
SET midpoint_x = x, midpoint_y = y FROM val WHERE surface_id = id;
ALTER TABLE $$$SCHEMA$$$.wallsurface ALTER midpoint_x TYPE float USING midpoint_x::float;
ALTER TABLE $$$SCHEMA$$$.wallsurface ALTER midpoint_y TYPE float USING midpoint_y::float;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--ROTATE SURFACES TO X-Y PLANE
-----------------------------------------------------------------------------
--ROTATE SLOPED POLYGONS X-Y PLANE AND PARALLEL TO Y- AND X-AXIS
UPDATE $$$SCHEMA$$$.wallsurface
SET geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y),
orig_geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y);
-----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --CALCULATE POLYGON AREA
  WITH val (id, are) AS (SELECT surface_id, ST_AREA(orig_geometry) FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.wallsurface
  SET area = are FROM val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT BOUNDINGBOX (2D) COORDINATES FOR EACH WALLSURFACE
  DROP TABLE IF EXISTS $$$SCHEMA$$$.bbox_wall;
  CREATE TABLE $$$SCHEMA$$$.bbox_wall AS
  (SELECT surface_id,
  ST_X(ST_POINTN(val.lines, val.index)) AS x,
  ST_Y(ST_POINTN(val.lines, val.index)) AS y
  FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
      FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
        FROM (SELECT ST_BOUNDARY((ST_DUMP(bbox.ge)).geom) AS geometr, surface_id
          FROM (SELECT ST_ENVELOPE(geometry) AS ge, surface_id AS surface_id
            FROM $$$SCHEMA$$$.wallsurface
        ) AS bbox
      ) AS polygon
    ) AS lines
  ) AS val
  );
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.bbox_wall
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
    (SELECT surface_id, aspect FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET aspect = asp FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT POLYGON HEIGHT
  WITH temp_val (id, height) AS
    (SELECT surface_id, ST_Z(ST_POINTN(val.lines, val.index))
      FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
        FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
          FROM (SELECT ST_BOUNDARY((ST_DUMP(geometry)).geom) AS geometr, surface_id
            FROM $$$SCHEMA$$$.wallsurface
        ) AS polygon
      ) AS lines
    ) AS val)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET z = height FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --EXTRACT BOUNDING BOX COORDINATES
  WITH temp_val (id, xmi, xma, ymi, yma) AS
    (SELECT surface_id, min(x), max(x), min(y), max(y) FROM $$$SCHEMA$$$.bbox_wall GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET x_min = xmi, x_max = xma, y_min = ymi, y_max = yma FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  DROP TABLE IF EXISTS $$$SCHEMA$$$.point_grid_wall;
  CREATE TABLE $$$SCHEMA$$$.point_grid_wall (surface_id bigint);
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'point_grid_wall', 'geometry', 0, 'GEOMETRY', 3, true);
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'bbox_wall', 'geometry', 0, 'GEOMETRY', 3, true);
  WITH temp_val (id, geo, ori_g) AS
    (SELECT surface_id, geometry, orig_geometry FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET geometry = geo, orig_geo = ori_g FROM temp_val WHERE surface_id = id;
  WITH temp_val (id,min_ind) AS
    (SELECT surface_id, min(ind) FROM $$$SCHEMA$$$.bbox_wall GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET valu = min_ind FROM temp_val WHERE surface_id = id;

  DELETE FROM $$$SCHEMA$$$.bbox_wall WHERE ind != valu;
  -----------------------------------------------------------------------------

  ALTER TABLE $$$SCHEMA$$$.point_grid_wall
  ADD i int,
  ADD j int,
  ADD imax int,
  ADD jmax int,
  ADD geom_texture geometry;
    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION wall_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.wall_points(geometry, orig_geo, surface_id, x_min, y_min, x_max, y_max, grid_constant, z, off_set, srid) FROM $$$SCHEMA$$$.bbox_wall;
    -----------------------------------------------------------------------------------------------------------------
  WITH temp_val (id) AS
    (SELECT DISTINCT surface_id FROM $$$SCHEMA$$$.point_grid_wall WHERE geometry IS NOT NULL)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET point_generated = true FROM temp_val WHERE surface_id = id;

    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION wall_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.wall_points2(orig_geo, surface_id, z, off_set, grid_constant) FROM $$$SCHEMA$$$.bbox_wall WHERE NOT point_generated;
    -----------------------------------------------------------------------------------------------------------------
  -- CALL FUNCTION $$$SCHEMA$$$.texure_param_wall() to stor rotated geometry and max/min values of i and j
  -- PERFORM $$$SCHEMA$$$.texture_param_wall(grid_constant);

  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.point_grid_wall
  ADD inclination real,
  ADD aspect real,
  ADD area real,
  ADD midpoint_x real,
  ADD midpoint_y real,
  ADD building_id bigint;
  WITH temp_val (id, slo, asp, mid_x, mid_y, are, bui) AS
    (SELECT surface_id, inclination, aspect, midpoint_x, midpoint_y, area, building_id FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.point_grid_wall
  SET inclination = slo, aspect = asp, midpoint_x = mid_x, midpoint_y = mid_y, area = are, building_id = bui FROM temp_val WHERE surface_id = id;
  ALTER TABLE $$$SCHEMA$$$.point_grid_wall
  ADD wp_id SERIAL NOT NULL;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --ROTATE POLYGONS AND POINT GRIDS TO ORIGINAL POSITION
  UPDATE $$$SCHEMA$$$.wallsurface
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y),
  orig_geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
  UPDATE $$$SCHEMA$$$.point_grid_wall
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.wallpoint;
CREATE TABLE $$$SCHEMA$$$.wallpoint AS
  (SELECT surface_id, i, j,imax, jmax,geom_texture, inclination, aspect, (ST_DUMP(geometry)).geom AS geometry, area, building_id FROM $$$SCHEMA$$$.point_grid_wall);
ALTER TABLE $$$SCHEMA$$$.wallpoint
ADD wp_id bigint NOT NULL DEFAULT nextval('sunpot.wallpoint_wp_id_seq'::regclass),
ADD x double precision,
ADD y double precision,
ADD z double precision;
WITH temp_val (id, are) AS
(SELECT surface_id, area/cou FROM
  (SELECT count(wp_id) AS cou, max(area) AS area, surface_id AS surface_id
    FROM $$$SCHEMA$$$.wallpoint group by surface_id order by surface_id) AS va)
UPDATE $$$SCHEMA$$$.wallpoint
SET area = are FROM temp_val WHERE surface_id = id;
UPDATE $$$SCHEMA$$$.wallpoint
SET x = ST_X(geometry), y = ST_Y(geometry), z = ST_Z(geometry);
--------------------------------------------------------------------------------------------------------------------------------------------------
END;
$$ LANGUAGE plpgsql;


CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.wallsurface_pointgrid(grid_constant int, off_set double precision, srid int, tileid int) RETURNS void AS $$
BEGIN
--------------------------------------------------------------------------------------------------------------------------------------------------
--JOIN BETWEEN surface_geometry AND thematic_surface
DROP TABLE IF EXISTS $$$SCHEMA$$$.wallsurface;
CREATE TABLE $$$SCHEMA$$$.wallsurface AS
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
  sunpot.tile_building tb
WHERE
	sg.parent_id IS NOT NULL
	AND tb.tile_id = tileid
	AND ts.objectclass_id = 34
	AND co.id = b.building_root_id
	AND b.id = ts.building_id
	AND ts.lod2_multi_surface_id = sg.root_id
	AND tb.building_root_id = b.building_root_id
);
-----------------------------------------------------------------------------
ALTER TABLE $$$SCHEMA$$$.wallsurface
ADD inclination real,
ADD aspect real,
ADD area real,
ADD midpoint_x real,
ADD midpoint_y real,
ADD direction real,
ADD exterior_ring geometry;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--REMOVE INTERIOR POLYGON RING(S)
DELETE FROM $$$SCHEMA$$$.wallsurface WHERE path > 0;
--------------------------------------------------------------------------------------------------------------------------------------------------
--CALCULATIONS
-----------------------------------------------------------------------------
-- CALCULATE NORMAL VECTOR, ASPECT AND SLOPE FOR EACH SURFACE
DROP TABLE IF EXISTS $$$SCHEMA$$$.normalen;
CREATE TABLE $$$SCHEMA$$$.normalen (surface_id bigint, hx double precision, hy double precision, hz double precision);
-----------------------------------------------------------------------------
  
  --CALL FUNCTION normalvector (CALCULATION OF NORMAL VECTOR--
  PERFORM $$$SCHEMA$$$.normalvector(surface_id, geometry) FROM $$$SCHEMA$$$.wallsurface;
  ------------------------------------------------------------

-----------------------------------------------------------------------------
-- ADD CALCULATED ASPECT AND SLOPE VALUES TO EACH SURFACE
WITH temp_val (id, asp, slo) AS
(SELECT surface_id, atan2(hx,hy), pi()/2.0 + atan2(hz,(sqrt(hx*hx+hy*hy))) FROM $$$SCHEMA$$$.normalen)
UPDATE $$$SCHEMA$$$.wallsurface
SET aspect = asp, inclination = slo FROM temp_val WHERE surface_id = id;
-----------------------------------------------------------------------------
-----------------------------------------------------------------------------
UPDATE $$$SCHEMA$$$.wallsurface
SET aspect = aspect + 2*pi() WHERE aspect < 0;
UPDATE $$$SCHEMA$$$.wallsurface
SET aspect = aspect + pi();
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
--DETERMINE CENTERPOINT OF POLYGON, EXTRACT X- AND Y-COORDINATES
WITH val (id, x, y) AS (SELECT surface_id, ST_X(ST_Centroid(geometry)), ST_Y(ST_Centroid(geometry)) FROM $$$SCHEMA$$$.wallsurface)
UPDATE $$$SCHEMA$$$.wallsurface
SET midpoint_x = x, midpoint_y = y FROM val WHERE surface_id = id;
ALTER TABLE $$$SCHEMA$$$.wallsurface ALTER midpoint_x TYPE float USING midpoint_x::float;
ALTER TABLE $$$SCHEMA$$$.wallsurface ALTER midpoint_y TYPE float USING midpoint_y::float;
-----------------------------------------------------------------------------
--------------------------------------------------------------------------------------------------------------------------------------------------
--ROTATE SURFACES TO X-Y PLANE
-----------------------------------------------------------------------------
--ROTATE SLOPED POLYGONS X-Y PLANE AND PARALLEL TO Y- AND X-AXIS
UPDATE $$$SCHEMA$$$.wallsurface
SET geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y),
orig_geometry = ST_TRANSLATE(ST_ROTATEX(ST_ROTATE(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), aspect), inclination), midpoint_x, midpoint_y);
-----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --CALCULATE POLYGON AREA
  WITH val (id, are) AS (SELECT surface_id, ST_AREA(orig_geometry) FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.wallsurface
  SET area = are FROM val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT BOUNDINGBOX (2D) COORDINATES FOR EACH WALLSURFACE
  DROP TABLE IF EXISTS $$$SCHEMA$$$.bbox_wall;
  CREATE TABLE $$$SCHEMA$$$.bbox_wall AS
  (SELECT surface_id,
  ST_X(ST_POINTN(val.lines, val.index)) AS x,
  ST_Y(ST_POINTN(val.lines, val.index)) AS y
  FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
      FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
        FROM (SELECT ST_BOUNDARY((ST_DUMP(bbox.ge)).geom) AS geometr, surface_id
          FROM (SELECT ST_ENVELOPE(geometry) AS ge, surface_id AS surface_id
            FROM $$$SCHEMA$$$.wallsurface
        ) AS bbox
      ) AS polygon
    ) AS lines
  ) AS val
  );
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  ALTER TABLE $$$SCHEMA$$$.bbox_wall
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
    (SELECT surface_id, aspect FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET aspect = asp FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  --EXTRACT POLYGON HEIGHT
  WITH temp_val (id, height) AS
    (SELECT surface_id, ST_Z(ST_POINTN(val.lines, val.index))
      FROM (SELECT lines.lines, generate_series(1,lines.v) AS index , surface_id
        FROM (SELECT polygon.geometr AS lines, ST_NUMPOINTS(polygon.geometr) AS v, surface_id
          FROM (SELECT ST_BOUNDARY((ST_DUMP(geometry)).geom) AS geometr, surface_id
            FROM $$$SCHEMA$$$.wallsurface
        ) AS polygon
      ) AS lines
    ) AS val)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET z = height FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --EXTRACT BOUNDING BOX COORDINATES
  WITH temp_val (id, xmi, xma, ymi, yma) AS
    (SELECT surface_id, min(x), max(x), min(y), max(y) FROM $$$SCHEMA$$$.bbox_wall GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET x_min = xmi, x_max = xma, y_min = ymi, y_max = yma FROM temp_val WHERE surface_id = id;
  -----------------------------------------------------------------------------
  DROP TABLE IF EXISTS $$$SCHEMA$$$.point_grid_wall;
  CREATE TABLE $$$SCHEMA$$$.point_grid_wall (surface_id bigint);
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'point_grid_wall', 'geometry', 0, 'GEOMETRY', 3, true);
  -----------------------------------------------------------------------------
  -----------------------------------------------------------------------------
  PERFORM AddGeometryColumn('$$$SCHEMA$$$', 'bbox_wall', 'geometry', 0, 'GEOMETRY', 3, true);
  WITH temp_val (id, geo, ori_g) AS
    (SELECT surface_id, geometry, orig_geometry FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET geometry = geo, orig_geo = ori_g FROM temp_val WHERE surface_id = id;
  WITH temp_val (id,min_ind) AS
    (SELECT surface_id, min(ind) FROM $$$SCHEMA$$$.bbox_wall GROUP BY surface_id)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET valu = min_ind FROM temp_val WHERE surface_id = id;

  DELETE FROM $$$SCHEMA$$$.bbox_wall WHERE ind != valu;
  -----------------------------------------------------------------------------

  ALTER TABLE $$$SCHEMA$$$.point_grid_wall
  ADD i int,
  ADD j int,
  ADD imax int,
  ADD jmax int,
  ADD geom_texture geometry;
    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION wall_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.wall_points(geometry, orig_geo, surface_id, x_min, y_min, x_max, y_max, grid_constant, z, off_set, srid) FROM $$$SCHEMA$$$.bbox_wall;
    -----------------------------------------------------------------------------------------------------------------
  WITH temp_val (id) AS
    (SELECT DISTINCT surface_id FROM $$$SCHEMA$$$.point_grid_wall WHERE geometry IS NOT NULL)
  UPDATE $$$SCHEMA$$$.bbox_wall
  SET point_generated = true FROM temp_val WHERE surface_id = id;

    -----------------------------------------------------------------------------------------------------------------
    --CALL FUNCTION wall_points(id, xmin [m], ymin [m], xmax [m], ymax [m], gridconstant [cm], z, offset [m], SRID)--
    PERFORM $$$SCHEMA$$$.wall_points2(orig_geo, surface_id, z, off_set, grid_constant) FROM $$$SCHEMA$$$.bbox_wall WHERE NOT point_generated;
    -----------------------------------------------------------------------------------------------------------------
  -- CALL FUNCTION $$$SCHEMA$$$.texure_param_wall() to stor rotated geometry and max/min values of i and j
  -- PERFORM $$$SCHEMA$$$.texture_param_wall(grid_constant);

  ALTER TABLE $$$SCHEMA$$$.point_grid_wall
  ADD inclination real,
  ADD aspect real,
  ADD area real,
  ADD midpoint_x real,
  ADD midpoint_y real,
  ADD building_id bigint;
  WITH temp_val (id, slo, asp, mid_x, mid_y, are, bui) AS
    (SELECT surface_id, inclination, aspect, midpoint_x, midpoint_y, area, building_id FROM $$$SCHEMA$$$.wallsurface)
  UPDATE $$$SCHEMA$$$.point_grid_wall
  SET inclination = slo, aspect = asp, midpoint_x = mid_x, midpoint_y = mid_y, area = are, building_id = bui FROM temp_val WHERE surface_id = id;
  ALTER TABLE $$$SCHEMA$$$.point_grid_wall
  ADD wp_id SERIAL NOT NULL;
  -----------------------------------------------------------------------------

  -----------------------------------------------------------------------------
  --ROTATE POLYGONS AND POINT GRIDS TO ORIGINAL POSITION
  UPDATE $$$SCHEMA$$$.wallsurface
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y),
  orig_geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(orig_geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
  UPDATE $$$SCHEMA$$$.point_grid_wall
  SET geometry = ST_TRANSLATE(ST_ROTATE(ST_ROTATEX(ST_TRANSLATE(geometry, - midpoint_x, - midpoint_y), - inclination), -aspect), midpoint_x, midpoint_y);
--------------------------------------------------------------------------------------------------------------------------------------------------
-----------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.wallpoint;
CREATE TABLE $$$SCHEMA$$$.wallpoint AS
  (SELECT surface_id, i, j,imax, jmax,geom_texture, inclination, aspect, (ST_DUMP(geometry)).geom AS geometry, area, building_id FROM $$$SCHEMA$$$.point_grid_wall);
ALTER TABLE $$$SCHEMA$$$.wallpoint
ADD wp_id bigint NOT NULL DEFAULT nextval('sunpot.wallpoint_wp_id_seq'::regclass),
ADD x double precision,
ADD y double precision,
ADD z double precision;
WITH temp_val (id, are) AS
(SELECT surface_id, area/cou FROM
  (SELECT count(wp_id) AS cou, max(area) AS area, surface_id AS surface_id
    FROM $$$SCHEMA$$$.wallpoint group by surface_id order by surface_id) AS va)
UPDATE $$$SCHEMA$$$.wallpoint
SET area = are FROM temp_val WHERE surface_id = id;
UPDATE $$$SCHEMA$$$.wallpoint
SET x = ST_X(geometry), y = ST_Y(geometry), z = ST_Z(geometry);
--------------------------------------------------------------------------------------------------------------------------------------------------
END;
$$ LANGUAGE plpgsql;

