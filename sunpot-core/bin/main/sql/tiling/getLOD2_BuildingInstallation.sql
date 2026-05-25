SELECT
  sg.geometry,
  sg.id,
  Box2D(sg.geometry)
FROM 
  citydb.building_installation bi,
  surface_geometry sg
WHERE
  bi.lod2_brep_id = sg.root_id AND  
  bi.objectclass_id = 27 AND
  sg.geometry IS NOT NULL AND
  bi.building_id IN (
    SELECT 
      centroid.building_root_id
    FROM (
      SELECT
        b.building_root_id,
        ST_Centroid(ST_Extent(sg.geometry)) as center
      FROM 
        thematic_surface ts,
        surface_geometry sg,
        building b      
      WHERE 
        ts.lod2_multi_surface_id = sg.root_id AND
        b.id = ts.building_id AND
        sg.geometry IS NOT NULL AND
        ts.objectclass_id = 35
      GROUP by 
        b.building_root_id
      ) as centroid
    WHERE
      centroid.center && ?
  );