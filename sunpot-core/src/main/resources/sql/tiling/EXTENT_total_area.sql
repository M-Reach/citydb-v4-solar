SELECT ST_Extent(sg.geometry)
FROM thematic_surface ts
INNER JOIN surface_geometry sg
ON ts.lod2_multi_surface_id = sg.root_id
WHERE sg.geometry IS NOT NULL;
