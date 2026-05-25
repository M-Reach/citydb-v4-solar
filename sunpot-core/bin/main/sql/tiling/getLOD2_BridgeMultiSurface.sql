select
  sg.geometry,
  sg.id surface_geometry_id,
  BOX2D(sg.geometry)
FROM
  surface_geometry sg,
  bridge br
WHERE
  br.lod2_multi_surface_id = sg.root_id AND
  sg.geometry IS NOT NULL AND
  sg.geometry && ?;

--select
--  sg.geometry,
--  sg.id surface_geometry_id,
--  BOX2D(sg.geometry)
--FROM
--  surface_geometry sg,
--  building b
--WHERE
--  b.lod2_multi_surface_id = sg.root_id AND
--  sg.parent_id IS NOT NULL AND
--  b.building_root_id IN (
--SELECT
--  centroid.building_root_id
--FROM (
--  SELECT
--    b.building_root_id,
--    ST_Centroid(ST_Extent(sg.geometry)) as center
--  FROM
--    surface_geometry sg,
--    building b
--  WHERE
--    b.lod2_multi_surface_id = sg.root_id AND
--    sg.parent_id IS NOT NULL
--  GROUP by
--    b.building_root_id
--  ) as centroid
--WHERE
--  centroid.center && ?);





-- select 
--   sg.geometry, 
--   sg.id surface_geometry_id,
--   BOX2D(sg.geometry) 
-- FROM 
--   surface_geometry sg,
--   bridge br      
-- WHERE 
--   br.lod2_multi_surface_id = sg.root_id AND
--   sg.parent_id IS NOT NULL AND 
--   ST_Centroid(sg.geometry) && ?;

-- CREATE INDEX 
-- idx_surface_geometry_centroid
-- ON surface_geometry
-- USING GIST (ST_Centroid(geometry));
-- 
-- vacuum analyze surface_geometry

--set enable_seqscan=false;
