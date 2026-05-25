SELECT 
  rp.id,
  rp.surfacetype,
  rp.thematic_id,
  co1.gmlid AS thematic_gmlid,
  rp.building_id, co2.gmlid AS bldg_gmlid,
  rp.month, rp.area_surface, rp.area_point,
  rp.directrad,
  rp.diffuserad,
  rp.globalrad,
  rp.svf,
  rp.diffuseamount,
  ST_X(rp.geom) x,
  ST_Y(rp.geom) y,
  ST_Z(rp.geom) z 
FROM 
  $$$SCHEMA$$$.results_points rp,
  citydb.cityobject co1,
  citydb.cityobject co2 
WHERE 
  rp.thematic_id = co1.id AND 
  rp.building_id = co2.id