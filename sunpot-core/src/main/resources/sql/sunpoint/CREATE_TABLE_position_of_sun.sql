-- Create Table position_of_sun -----------------------------------------------
--    Comments go here
-------------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.position_of_sun CASCADE;
CREATE TABLE $$$SCHEMA$$$.position_of_sun (
  idx               serial primary key,
  year              int,
  month             int,
  day               int,
  hour              real,
  x                 double precision,
  y                 double precision,
  z                 double precision,
  azimuth           real,
  zenith            real,
  point             geometry,
  m                 double precision,
  direct_rad        double precision,
  diffuse_rad       double precision,
  direct_rad_horiz  double precision,
  diff_rad_horiz    double precision
);