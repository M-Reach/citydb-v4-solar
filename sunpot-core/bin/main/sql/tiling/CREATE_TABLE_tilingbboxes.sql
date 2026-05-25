-- Creates table for intersection and surface BBox of tiles
--
-- id -> id of Tilecontainer
-- surfacegeom -> Polygon of surface BBOX
-- intergeom -> Polygon of intersectiongeometry BBOX
DROP TABLE IF EXISTS $$$SCHEMA$$$.tilingbboxes CASCADE;
CREATE TABLE $$$SCHEMA$$$.tilingbboxes (
  id serial,
  i int,
  j int,
  surfacegeom geometry(PolygonZ) NOT NULL,
  intergeom geometry(PolygonZ) NOT NULL,
  dgmgeom geometry(PolygonZ) NOT NULL,
  workerinfo varchar(64),
  status smallint NOT NULL,
  retries_left smallint NOT NULL,
  start_time timestamptz,
  end_time timestamptz,
  PRIMARY KEY(id)
);

create index status on $$$SCHEMA$$$.tilingbboxes
using btree (status asc) with (fillfactor = 100);

create index i_row on $$$SCHEMA$$$.tilingbboxes
using btree (i) with (fillfactor = 100);

create index j_col on $$$SCHEMA$$$.tilingbboxes
using btree (j) with (fillfactor = 100);

create index retries_left on $$$SCHEMA$$$.tilingbboxes
using btree (retries_left) with (fillfactor = 100);

create index start_time on $$$SCHEMA$$$.tilingbboxes
using btree (start_time) with (fillfactor = 100);

create index end_time on $$$SCHEMA$$$.tilingbboxes
using btree (end_time) with (fillfactor = 100);

create index surfacegeom on $$$SCHEMA$$$.tilingbboxes
using gist (surfacegeom gist_geometry_ops_2d) with (fillfactor = 100);

create index intergeom on $$$SCHEMA$$$.tilingbboxes
using gist (intergeom gist_geometry_ops_2d) with (fillfactor = 100);

create index dgmgeom on $$$SCHEMA$$$.tilingbboxes
using gist (dgmgeom gist_geometry_ops_2d) with (fillfactor = 100);