-------------------------------------------------------------------------------
-- IMPORTANT NOTICE: This software is neither free nor Open Source.
-- It has been privately developed and implemented by 
--  Bruno Willenborg, <a href=mailto:bruno.willenborg.de>bruno.willenborg.de</a>
--  Maximilian Sindram, <a href=mailto:master.de>master.de</a>
--  Thomas H. Kolbe, <a href=mailto:tk.org>tk.org</a>
--
-- The full copyright 2015-2018 of this software is with the authors. 
-- Usage and extension of the software is allowed to licensed users only.
--
-- The implementation is based on concepts and findings developed
-- at the Chair of Geoinformatics, Technical University of Munich (TUM),
-- all of which have been published in articles and technical reports.
-------------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.update_texture_coordinates(grid_constant int, off_set double precision, srid int) RETURNS void AS $$

BEGIN

-- run update scripts to create pointgrid again
PERFORM $$$SCHEMA$$$.update_roofsurface_pointgrid(grid_constant,off_set, srid);
PERFORM $$$SCHEMA$$$.update_wallsurface_pointgrid(grid_constant,off_set, srid);

-- update textureparam in citydb schema for walls
WITH subquery AS(
	select 
		max(geom_texture) as texture_coordinates, 
		max(surface_id) as surface_id 
	from 
		$$$SCHEMA$$$.point_grid_wall
	group by surface_id
)

UPDATE 
	citydb.textureparam
SET 
	texture_coordinates=subquery.texture_coordinates
FROM 
	subquery,
	citydb.appearance,
	citydb.appear_to_surface_data
WHERE 
	textureparam.surface_geometry_id = subquery.surface_id AND
	textureparam.surface_data_id = appear_to_surface_data.surface_data_id AND
	appear_to_surface_data.appearance_id = appearance.id AND
	appearance.theme Like 'GlobalRad%';

-- update textureparam in citydb schema for roofs
WITH subquery AS(
	select 
		max(geom_texture) as texture_coordinates, 
		max(surface_id) as surface_id 
	from 
		$$$SCHEMA$$$.point_grid_roof
	group by surface_id
)

UPDATE 
	citydb.textureparam
SET 
	texture_coordinates=subquery.texture_coordinates
FROM 
	subquery,
	citydb.appearance,
	citydb.appear_to_surface_data
WHERE 
	textureparam.surface_geometry_id = subquery.surface_id AND
	textureparam.surface_data_id = appear_to_surface_data.surface_data_id AND
	appear_to_surface_data.appearance_id = appearance.id AND
	appearance.theme Like 'GlobalRad%';
	
END;
$$ LANGUAGE plpgsql;