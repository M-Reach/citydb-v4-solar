-- Get composite representation of LoD1 Solid
SELECT
    sg2.geometry,
    sg2.id,
    BOX2d(sg2.geometry)
FROM building b, surface_geometry sg, surface_geometry sg2
WHERE b.lod1_solid_id = sg.root_id
    AND sg.is_composite = 1
    AND sg.id = sg2.parent_id
    AND sg2.geometry IS NOT NULL
    AND b.building_root_id IN (
        SELECT centroid.building_root_id
        FROM (
            SELECT
                b.building_root_id,
                ST_Centroid(ST_Extent(sg2.geometry)) as center
            FROM building b, surface_geometry sg, surface_geometry sg2
            WHERE b.lod1_solid_id = sg.root_id
                AND sg.is_composite = 1
                AND sg.id = sg2.parent_id
                AND sg2.geometry IS NOT NULL
            GROUP by b.building_root_id
        ) as centroid
        WHERE
        centroid.center && ?
    );