DROP INDEX IF EXISTS $$$SCHEMA$$$.position_of_sun_direct_rad;
DROP INDEX IF EXISTS $$$SCHEMA$$$.position_of_sun_diffuse_rad;
DROP INDEX IF EXISTS $$$SCHEMA$$$.position_of_sun_month;

CREATE INDEX position_of_sun_direct_rad ON $$$SCHEMA$$$.position_of_sun
USING btree ( direct_rad ASC NULLS LAST)  WITH (FILLFACTOR = 100);

CREATE INDEX position_of_sun_diffuse_rad ON $$$SCHEMA$$$.position_of_sun
USING btree ( diffuse_rad ASC NULLS LAST)  WITH (FILLFACTOR = 100);

CREATE INDEX position_of_sun_month ON $$$SCHEMA$$$.position_of_sun
USING btree ( month ASC NULLS LAST)  WITH (FILLFACTOR = 100);