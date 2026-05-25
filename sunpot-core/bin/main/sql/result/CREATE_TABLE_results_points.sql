-- create table results -------------------------------------------------------
--
-------------------------------------------------------------------------------
DROP TABLE IF EXISTS $$$SCHEMA$$$.results_points CASCADE;
CREATE TABLE $$$SCHEMA$$$.results_points (
  id                bigint not null,
  i                 integer,
  j                 integer,
  imax              integer,
  jmax              integer,
  surfacetype       varchar(20) not null,
  surface_id        bigint not null,
  thematic_id       bigint not null,
  building_id       bigint not null,
  month             integer not null,
  area_surface      double precision not null,
  area_point        double precision not null,
  directrad         double precision,
  diffuserad        double precision,
  globalrad         double precision,
  svf               double precision,
  diffuseamount     double precision,
  x                 double precision,
  y                 double precision,
  z                 double precision,
  tex_coords_wkt    varchar,
  geom              geometry(PointZ),
  geom_texture      geometry
);
