DROP INDEX IF EXISTS $$$SCHEMA$$$.roofsurface_surface_id;
DROP INDEX IF EXISTS $$$SCHEMA$$$.roofsurface_thematic_id;
DROP INDEX IF EXISTS $$$SCHEMA$$$.roofsurface_building_id;

CREATE INDEX roofsurface_surface_id ON $$$SCHEMA$$$.roofsurface
USING btree ( surface_id ASC NULLS LAST)  WITH (FILLFACTOR = 100);

CREATE INDEX roofsurface_thematic_id ON $$$SCHEMA$$$.roofsurface
USING btree ( thematic_id ASC NULLS LAST) WITH (FILLFACTOR = 100);

CREATE INDEX roofsurface_building_id ON $$$SCHEMA$$$.roofsurface
USING btree ( building_id ASC NULLS LAST) WITH (FILLFACTOR = 100);
