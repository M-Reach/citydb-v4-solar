-- Create Table hemisphere ----------------------------------------------------
--    Comments go here
-------------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.hemisphere CASCADE;
CREATE TABLE $$$SCHEMA$$$.hemisphere (
  hemisphere_id         serial primary key,
  x                     double precision,
  y                     double precision,
  z                     double precision,
  azimut                real,
  zenit                 real,
  area                  real,
  weight_diff           double precision,
  geom                  geometry(geometryz),
  calibration_value     double precision,
  count_points          int,
  anteil_diff           double precision,
  calibration_diffrad   double precision
);

-- SELECT AddGeometryColumn(
  -- '$$$SCHEMA$$$',
  -- 'hemisphere', 
  -- 'geom', 
  -- 0,
  -- 'GEOMETRY', 
  -- 3,
  -- true
-- );
