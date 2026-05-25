DROP INDEX IF EXISTS $$$SCHEMA$$$.surfaces_surface_id;
CREATE INDEX surfaces_surface_id
ON $$$SCHEMA$$$.surfaces
USING btree(surface_id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.surfaces_thematic_id;
CREATE INDEX surfaces_thematic_id
ON $$$SCHEMA$$$.surfaces
USING btree(thematic_id)
WITH (fillfactor=100);


DROP INDEX IF EXISTS $$$SCHEMA$$$.surfaces_building_id;
CREATE INDEX surfaces_building_id
ON $$$SCHEMA$$$.surfaces
USING btree(building_id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.surfaces_surfacetype;
CREATE INDEX surfaces_surfacetype
ON $$$SCHEMA$$$.surfaces
USING btree(surfacetype)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.surfaces_all_ids;
CREATE INDEX surfaces_all_ids
ON $$$SCHEMA$$$.surfaces
USING btree(surface_id, thematic_id, building_id)
WITH (fillfactor=100);
