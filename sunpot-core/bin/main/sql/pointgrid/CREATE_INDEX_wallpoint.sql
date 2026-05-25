DROP INDEX IF EXISTS wallpoint_wp_id;

CREATE INDEX wallpoint_wp_id ON $$$SCHEMA$$$.wallpoint
USING btree ( wp_id ASC NULLS LAST) WITH (FILLFACTOR = 100);
