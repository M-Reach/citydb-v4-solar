DROP TABLE IF EXISTS $$$SCHEMA$$$.tile_building;
CREATE TABLE $$$SCHEMA$$$.tile_building (
	tile_id int NOT NULL,
	building_root_id bigint NOT NULL
);

INSERT INTO	$$$SCHEMA$$$.tile_building
SELECT DISTINCT
	  t.id tile_id,
	  b.building_root_id building_root_id
FROM
	$$$SCHEMA$$$.tilingbboxes t,
	citydb.thematic_surface ts,
	citydb.surface_geometry sg,
	citydb.building b
WHERE
	ts.lod2_multi_surface_id = sg.root_id AND
	b.id = ts.building_id AND
	sg.geometry IS NOT NULL AND
	ts.objectclass_id IN (33, 35) AND
	t.surfacegeom && ST_Centroid(sg.geometry);

ALTER TABLE $$$SCHEMA$$$.tile_building DROP CONSTRAINT IF EXISTS tile_bulding_pkey;
ALTER TABLE $$$SCHEMA$$$.tile_building
ADD PRIMARY KEY (tile_id, building_root_id);

DROP INDEX IF EXISTS $$$SCHEMA$$$.tile_building_tile_id;
CREATE INDEX tile_building_tile_id
ON $$$SCHEMA$$$.tile_building
USING btree(tile_id)
WITH (fillfactor=100);

DROP INDEX IF EXISTS $$$SCHEMA$$$.tile_building_building_root_id;
CREATE INDEX tile_building_building_root_id
ON $$$SCHEMA$$$.tile_building
USING btree(building_root_id)
WITH (fillfactor=100);

