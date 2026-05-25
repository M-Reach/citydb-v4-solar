DROP VIEW IF EXISTS $$$SCHEMA$$$.results_points_gmlid_year;
CREATE OR REPLACE VIEW $$$SCHEMA$$$.results_points_gmlid_year AS
SELECT rp.id,
  rp.surfacetype,
  rp.surface_id,
  sg.gmlid AS surface_geometry_gmlid,
  rp.thematic_id,
  co1.gmlid AS thematic_gmlid,
  rp.building_id,
  co2.gmlid AS building_gmlid,
  rp.area_surface,
  rp.area_point,
  SUM(rp.directrad) AS directrad_year,
  SUM(rp.diffuserad) AS diffuserad_year,
  SUM(rp.globalrad) AS globalrad_year,
  rp.svf,
  rp.geom
FROM cityobject co1,
  cityobject co2,
  $$$SCHEMA$$$.results_points rp,
  surface_geometry sg
WHERE co1.id = rp.thematic_id AND co2.id = rp.building_id AND rp.surface_id = sg.id
GROUP BY rp.id, rp.surfacetype, rp.surface_id, sg.gmlid, rp.thematic_id, co1.gmlid, rp.building_id, co2.gmlid, rp.area_surface, rp.area_point, rp.svf, rp.geom
ORDER BY rp.surfacetype, rp.id;
