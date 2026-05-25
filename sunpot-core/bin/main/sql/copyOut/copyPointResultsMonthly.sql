select 
  id id_point,
  surfacetype,
  thematic_id,
  building_id,
  month,
  area_surface,
  area_point,
  directrad,
  diffuserad,
  globalrad,
  svf,
  diffuseamount,
  ST_SRID(geom) srid,
  ST_x(geom) x,
  ST_y(geom) y,
  ST_z(geom) z
from 
  $$$SCHEMA$$$.results_points
where
  month = 