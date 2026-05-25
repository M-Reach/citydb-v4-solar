-- Reads texture information to create appearance model
-- skyview factor maximum
select
  rs.surface_id,
  rs.i,
  rs.j,
  rs.imax,
  rs.jmax, 
  rs.geom_texture,
  rs.svf
from
  $$$SCHEMA$$$.results_points rs
where 
  month = 1
order by
  rs.surface_id;