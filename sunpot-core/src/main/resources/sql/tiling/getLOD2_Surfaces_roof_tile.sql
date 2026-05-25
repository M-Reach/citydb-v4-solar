SELECT 
  rp.rp_id, 
  rp.x, 
  rp.y, 
  rp.z, 
  rp.area rp_area, 
  rs.surface_id,
  rs.thematic_id, 
  rs.building_id, 
  rs.aspect, 
  rs.inclination, 
  rs.area rs_area,
  rp.i,
  rp.j,
  rp.imax,
  rp.jmax,
  ST_AsText(rp.geom_texture)
FROM 
  $$$SCHEMA$$$.roofpoint rp,
  $$$SCHEMA$$$.roofsurface rs
where 
  rp.surface_id = rs.surface_id
order by 
  rs.surface_id, 
  rp.rp_id;
