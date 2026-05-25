-- Query TIN triangles from DB ------------------------------------------------
-- Params:
--  #1  VARCHAR[]     GMLIDs
--  #2  BBOX2D        BBox tile
--  #3  BBOX3D        BBox tile
-------------------------------------------------------------------------------

select
  ST_Extent(sg.geometry)
from
  building b,
  surface_geometry sg
where
  b.lod2_solid_id = sg.root_id and
  sg.geometry IS NOT null
  ;


select
  ST_Extent(sg.geometry)
from
  tin_relief tr,
  surface_geometry sg
where
  tr.surface_geometry_id = sg.root_id and
  sg.geometry IS NOT null
  ;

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
    SELECT unnest(ARRAY[ 'rf_TH18_tin_sufTol_5','rf_TH93_tin_sufTol_5','rf_TH301_tin_sufTol_5' ])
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
        sg.geometry && ST_SetSRID(ST_MakeBox2D(ST_MakePoint(4338820.01, 5273640.61), ST_MakePoint(4338924.72, 5273727.02)),31468)
  ) as centroid
where
  centroid.center && ST_SetSRID(ST_MakeBox2D(ST_MakePoint(4338820.01, 5273640.61), ST_MakePoint(4338924.72, 5273727.02)),31468));

bldg "BOX(4338820.01 5273640.61,4338924.72 5273727.02)"
bldg bigger "BOX(4338220.01 5273040.61, 4338924.72 5273727.02)"
tin "BOX(4337000 5272000,4339999 5274999)"