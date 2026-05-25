DROP INDEX IF EXISTS $$$SCHEMA$$$.hemisphere_weight_diff;

CREATE INDEX hemisphere_weight_diff ON $$$SCHEMA$$$.hemisphere
USING btree ( weight_diff ASC NULLS LAST)  WITH (FILLFACTOR = 100);
