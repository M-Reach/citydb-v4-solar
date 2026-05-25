DROP INDEX IF EXISTS $$$SCHEMA$$$.roofpoint_rp_id;

CREATE INDEX roofpoint_rp_id ON $$$SCHEMA$$$.roofpoint
USING btree ( rp_id ASC NULLS LAST) WITH (FILLFACTOR = 100);