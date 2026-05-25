SELECT
  ST_Extent(sg.geometry)
FROM
  cityobject co,
  building b,
  thematic_surface ts,
  surface_geometry sg
WHERE co.id = b.building_root_id
  AND b.id = ts.building_id
  AND  ts.lod2_multi_surface_id = sg.root_id
  AND sg.geometry IS NOT NULL
  AND co.gmlid IN (SELECT UNNEST( ? ));