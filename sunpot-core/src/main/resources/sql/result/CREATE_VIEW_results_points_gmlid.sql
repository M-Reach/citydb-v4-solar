DROP VIEW IF EXISTS $$$SCHEMA$$$.results_points_gmlid;
CREATE OR REPLACE VIEW $$$SCHEMA$$$.results_points_gmlid AS
SELECT
  rp.id,
  rp.i,
  rp.j,
  rp.surfacetype,
  rp.surface_id,
  sg.gmlid surface_geometry_gmlid,
  rp.thematic_id,
  co1.gmlid AS thematic_gmlid,
  rp.building_id,
  co2.gmlid AS building_gmlid,
  rp.month,
  rp.area_surface,
  rp.area_point,
  rp.directrad,
  rp.diffuserad,
  rp.globalrad,
  rp.svf,
  rp.diffuseamount,
  rp.geom
FROM 
  cityobject co1,
  cityobject co2,
  $$$SCHEMA$$$.results_points rp,
  surface_geometry sg
WHERE
  co1.id = rp.thematic_id and
  co2.id = rp.building_id and
  rp.surface_id = sg.id;