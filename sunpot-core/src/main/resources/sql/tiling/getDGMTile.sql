-- Params ---------------------------------------------------------------------
-- #1   BBox DGM
-- #2   SRID
-- #3   BBox DGM
-- #4   BBox IntersGeom
-- #5   BBox IntersGeom
-- #6   SRID
------------------------------------------------------------------------------
WITH dgmextent as(
  SELECT ST_Buffer(ST_SetSRID(?, ?) ,1) ext
),
triangles as (
    SELECT
        ST_MakePolygon(ST_ExteriorRing((ST_DUMP(ST_ConstrainedDelaunayTriangles(ST_Collect(geom)))).geom)) geom
    FROM
    (
        SELECT
            geom
        FROM
            $$$SCHEMA$$$.dgm d
        WHERE
        -- All points inside DGM-Border and outside IntersGEOM + 1m buffer
            d.geom && ST_Buffer(?, 1) AND
            NOT d.geom && ST_Buffer(? , 1)
        UNION ALL
        -- BBox Intersection at zMin of Tile
        SELECT ST_Translate(ST_SetSRID(ST_Force3d( ? ), ?), 0,0, -1000)
        UNION ALL
        -- Buffered BBox DGM at zMin of Tile
        SELECT ST_Translate(ST_Force3D(ST_Buffer(e.ext,500)), 0,0, -1000)
        FROM dgmextent e
    ) a
)
SELECT
  t.geom,
  0 id
FROM triangles t
WHERE ST_Buffer((SELECT ext FROM dgmextent), 100 ) ~ t.geom;
