-- Reads texture information to create appearance model
-- monthy global rad
select
  rs.surface_id,
  rs.i,
  rs.j,
  rs.imax,
  rs.jmax, 
  rs.geom_texture,
  sum(rs.globalrad) globalradyear,
  rs.building_id
from
  $$$SCHEMA$$$.results_points rs
where
  month = ?
group by
  rs.id,
  rs.i,
  rs.j,
  rs.imax,
  rs.jmax,
  rs.surface_id,  
  rs.surfacetype,
  rs.thematic_id,
  rs.geom_texture,
  rs.building_id,
  rs.area_surface,
  rs.area_point,
  rs.svf,
  rs.geom  
order by
  rs.building_id,
  rs.surface_id;
