SELECT 
  wp.wp_id, 
  wp.x, 
  wp.y, 
  wp.z, 
  wp.area wp_area,
  ws.surface_id,
  ws.thematic_id, 
  ws.building_id, 
  ws.aspect, 
  ws.inclination, 
  ws.area ws_area,
  wp.i,
  wp.j,
  wp.imax,
  wp.jmax,
  ST_AsText(wp.geom_texture)
FROM 
  $$$SCHEMA$$$.wallpoint wp,
  $$$SCHEMA$$$.wallsurface ws
WHERE 
  wp.surface_id = ws.surface_id
ORDER BY 
  ws.surface_id, 
  wp.wp_id;
