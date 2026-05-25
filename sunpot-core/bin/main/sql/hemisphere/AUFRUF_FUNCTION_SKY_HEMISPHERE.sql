-- Call -----------------------------------------------------------------------
--   - step azimuth
--   - step zenith
--   - angle_offset   verschraubung
--   - SRID
-------------------------------------------------------------------------------

-- SELECT sky_halfdome(?,?,?,?);
--SELECT sky_halfdome(0.21, 0.157, 0.05, 31467);
--CREATE OR REPLACE FUNCTION sky_halfdome(step_a float, step_z double precision, ang_offset double precision, srid int) RETURNS void AS $$

-- Einfallswinkel auf eine hor. Fläche/Punkt
-- ALTER TABLE hemisphere
-- ADD calibration_value double precision;
UPDATE $$$SCHEMA$$$.hemisphere
SET calibration_value = cos(1.5707963267949 - zenit);
-- calibation_value = Prozent v. d. diffusen Rad. in abh. vom Zenitwinkel


-- zähle hemisphären punkte ---------------------------------------------------
-- ALTER TABLE hemisphere
-- ADD count_points int;
UPDATE $$$SCHEMA$$$.hemisphere
SET count_points = (SELECT COUNT (hemisphere_id) FROM $$$SCHEMA$$$.hemisphere);

-- anteil des diff strahlung pro hemis punkt durch weight_diff
-- weight diff = anteil des punktes an der gesamten hemisphären strahlung
-- ALTER TABLE hemisphere
-- ADD anteil_diff double precision;
UPDATE $$$SCHEMA$$$.hemisphere
SET anteil_diff = (1.0/count_points)/weight_diff;


-- ALTER TABLE hemisphere
-- ADD calibration_diffrad double precision;
UPDATE $$$SCHEMA$$$.hemisphere
SET calibration_diffrad = weight_diff*calibration_value;

WITH temp (val)
AS (SELECT sum(calibration_diffrad) FROM $$$SCHEMA$$$.hemisphere)
UPDATE $$$SCHEMA$$$.hemisphere
SET calibration_diffrad = val FROM temp;