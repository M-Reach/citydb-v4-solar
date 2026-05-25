SELECT
    ST_Extent(ST_Transform(sg.geometry, 4326))
 FROM
    thematic_surface ts,
    surface_geometry sg,
    building b
 WHERE
    ts.lod2_multi_surface_id = sg.root_id AND
    b.id = ts.building_id AND
    sg.parent_id IS NOT NULL AND
    ts.objectclass_id = 35;