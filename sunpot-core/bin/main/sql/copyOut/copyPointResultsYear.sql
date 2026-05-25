select 
  id id_point,
  surfacetype,
  thematic_id,
  building_id,
  area_surface,
  area_point,
  sum(directrad) directrad,
  sum(diffuserad) diffuserad,
  sum(globalrad) globalrad,
  svf,
  ST_SRID(geom) srid,
  ST_x(geom) x,
  ST_y(geom) y,
  ST_z(geom) z
from 
  $$$SCHEMA$$$.results_points
group by
  id_point,
  surfacetype,
  thematic_id,
  building_id,
  area_surface,
  area_point,
  svf,
  srid,
  x,
  y,
  z