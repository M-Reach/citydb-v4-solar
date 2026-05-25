-- add point geoms to results_points table after inserting results in java ----
with month as (
select 
  distinct month
from
  sunpot.position_of_sun
)
update sunpot.results_points rp
SET 
  geom = rs.geometry,
  geom_texture = rs.geom_texture
FROM
(
select
  wp.wp_id id,
  ws.thematic_id,
  month,
  wp.geometry,
  wp.geom_texture
from
  $$$SCHEMA$$$.wallsurface ws,
  $$$SCHEMA$$$.wallpoint wp,
  month
where
  ws.surface_id = wp.surface_id
union all
select
  rp.rp_id id,
  rs.thematic_id,
  month,
  rp.geometry,
  rp.geom_texture
from
  $$$SCHEMA$$$.roofsurface rs,
  $$$SCHEMA$$$.roofpoint rp,
  month
where
  rs.surface_id = rp.surface_id
) rs
WHERE
  rs.id = rp.id AND
  rs.thematic_id = rp.thematic_id AND
  rs.month = rp.month;
  
