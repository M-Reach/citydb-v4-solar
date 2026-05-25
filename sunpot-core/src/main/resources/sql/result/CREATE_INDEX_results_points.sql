ALTER TABLE $$$SCHEMA$$$.results_points
DROP CONSTRAINT IF EXISTS results_points_pkey;

ALTER TABLE $$$SCHEMA$$$.results_points
ADD PRIMARY KEY (thematic_id, id, month);

DROP INDEX IF EXISTS $$$SCHEMA$$$.results_points_id;
CREATE INDEX results_points_id
ON $$$SCHEMA$$$.results_points
USING btree(id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.results_points_surface_id;
CREATE INDEX results_points_surface_id
ON $$$SCHEMA$$$.results_points
USING btree(surface_id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.results_points_thematic_id;
CREATE INDEX results_points_thematic_id
ON $$$SCHEMA$$$.results_points
USING btree(thematic_id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.results_points_building_id;
CREATE INDEX results_points_building_id
ON $$$SCHEMA$$$.results_points
USING btree(building_id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.results_points_all_ids;
CREATE INDEX results_points_all_ids
ON $$$SCHEMA$$$.results_points
USING btree(building_id, thematic_id, surface_id)
WITH (fillfactor=100);

