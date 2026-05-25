DROP INDEX IF EXISTS $$$SCHEMA$$$.wallsurface_surface_id;
DROP INDEX IF EXISTS $$$SCHEMA$$$.wallsurface_thematic_id;
DROP INDEX IF EXISTS $$$SCHEMA$$$.wallsurface_building_id;

CREATE INDEX wallsurface_surface_id ON $$$SCHEMA$$$.wallsurface
USING btree ( surface_id ASC NULLS LAST) WITH (FILLFACTOR = 100);

CREATE INDEX wallsurface_thematic_id ON $$$SCHEMA$$$.wallsurface
USING btree ( thematic_id ASC NULLS LAST) WITH (FILLFACTOR = 100);

CREATE INDEX wallsurface_building_id ON $$$SCHEMA$$$.wallsurface
USING btree ( building_id ASC NULLS LAST) WITH (FILLFACTOR = 100);
