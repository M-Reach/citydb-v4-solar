-- CityDB v4 Solar - Solar Potential Analysis for CityGML Semantic 3D City Models
-- Copyright (C) 2015-2026 Chair of Geoinformatics, Technical University of Munich (TUM)
--
-- Licensed under the Apache License, Version 2.0 (the "License");
-- you may not use this file except in compliance with the License.
-- You may obtain a copy of the License at
--
--     http://www.apache.org/licenses/LICENSE-2.0
--
-- Unless required by applicable law or agreed to in writing, software
-- distributed under the License is distributed on an "AS IS" BASIS,
-- WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
-- See the License for the specific language governing permissions and
-- limitations under the License.
--
-- Authors:
--   - Bruno Willenborg
--   - Maximilian Sindram
--   - Thomas H. Kolbe (thomas.kolbe@tum.de)
--
-- The implementation is based on concepts and findings developed
-- at the Chair of Geoinformatics, Technical University of Munich (TUM),
-- all of which have been published in articles and technical reports.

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