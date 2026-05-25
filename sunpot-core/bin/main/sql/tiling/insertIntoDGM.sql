-- Insert unique points to dgm table ------------------------------------------
-- Params:
--  #1  VARCHAR[]     GMLIDs
-------------------------------------------------------------------------------
INSERT INTO $$$SCHEMA$$$.dgm(surface_geometry_id, geom)
SELECT DISTINCT ON (ST_AsBinary(geom))
  sub.id,
  geom
FROM
(select
  sg.id,
  (ST_DumpPoints(sg.geometry)).*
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
  sg.geometry IS NOT NULL AND
  cityob.gmlid IN (
    SELECT unnest(?)
  )
) as sub
where
  path > ARRAY[1,1];
