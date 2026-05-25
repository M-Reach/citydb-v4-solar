SELECT
  sg.geometry,
  sg.id,
  Box2D(sg.geometry)
FROM
  cityobject co,
  generic_cityobject gc,
  surface_geometry sg  
WHERE
  co.id = gc.id AND
  gc.lod2_brep_id = sg.root_id AND
  sg.geometry IS NOT NULL AND
  co.gmlid IN (
    SELECT unnest(?)
  ) AND
  gc.id IN (
   SELECT 
     centroid.id
   FROM (
      SELECT
        gc.id,
        ST_Centroid(ST_Extent(sg.geometry)) as center
      FROM 
        generic_cityobject gc,
        surface_geometry sg   
      WHERE 
        gc.lod2_brep_id = sg.root_id AND
        sg.geometry IS NOT NULL
      GROUP BY
        gc.id
    ) as centroid
    WHERE
      centroid.center && ?
  );      
