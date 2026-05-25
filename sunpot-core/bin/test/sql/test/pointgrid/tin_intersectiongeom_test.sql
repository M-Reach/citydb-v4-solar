-- Query TIN triangles from DB ------------------------------------------------
-- Params:
--  #1  VARCHAR[]     GMLIDs
--  #2  BBOX2D        BBox tile
--  #3  BBOX3D        BBox tile
-------------------------------------------------------------------------------
select
  sg.geometry,
  sg.id surface_geometry_id,  
  BOX2D(sg.geometry) 
FROM 
  citydb.tin_relief tr,
  citydb.surface_geometry sg,
  citydb.relief_component rc,
  citydb.relief_feat_to_rel_comp rftrc,
  citydb.relief_feature rf,
  citydb.cityobject cityob
where 
  tr.surface_geometry_id = sg.root_id AND
  cityob.id = rf.id AND
  rc.id = rftrc.relief_component_id AND
  tr.id = rc.id AND
  rf.id = rftrc.relief_feature_id AND
  sg.parent_id IS NOT NULL AND 
  cityob.gmlid IN (
    SELECT unnest(ARRAY['rf_TH18_tin_sufTol_5','rf_TH93_tin_sufTol_5','rf_TH301_tin_sufTol_5'])
  ) AND
  sg.id in (
    select 
      centroid.id
    from (
      SELECT
        sg.id,
        ST_Centroid(sg.geometry) as center
      FROM 
        citydb.tin_relief tr
      INNER JOIN 
        citydb.surface_geometry sg
      ON 
        tr.surface_geometry_id = sg.root_id
      WHERE 
        sg.parent_id IS NOT NULL AND
        sg.geometry && ST_SetSRID(ST_MakeBox2D(ST_MakePoint(569104.153, 5592030.997), ST_MakePoint(584104.153, 5607030.997)),25832)
  ) as centroid
where
  centroid.center && ST_SetSRID(ST_MakeBox2D(ST_MakePoint(569104.153, 5592030.997), ST_MakePoint(584104.153, 5607030.997)),25832));
  