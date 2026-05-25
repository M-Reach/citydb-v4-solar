-- SELECT sunpoints(2015, false, 1, 1.0, 48.8, 11.5, 1, 31467);
-- SELECT sunpoints(year_in int, leapyear boolean, step_d int (step of days), step_h real (step of hours), latitude double precision, longitude double precision, timezone int, elevation double precision, x double precision, y double precision, z double precision);

-- TODO uncomment when fme calibration is implemented

-- ALTER TABLE position_of_sun ADD COLUMN diff_rad_horiz double precision;

UPDATE $$$SCHEMA$$$.position_of_sun
SET diffuse_rad = diffuse_rad * 1.0/(SELECT DISTINCT calibration_diffrad FROM $$$SCHEMA$$$.hemisphere);
UPDATE $$$SCHEMA$$$.position_of_sun
SET diff_rad_horiz = diffuse_rad * (SELECT DISTINCT calibration_diffrad FROM $$$SCHEMA$$$.hemisphere);