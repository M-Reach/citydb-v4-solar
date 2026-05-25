-- Cleanup $$$SCHEMA$$$.PostgreSQL DB -----------------------------------------------
--    Removes functions
-------------------------------------------------------------------------------

-- hemisphere
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.sky_halfdome');

-- pointgrid
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.create_triangles');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.flatroof_direction');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.normalvector');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.roof_points');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.roof_points2');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.roofsurface_pointgrid');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.wall_points');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.wall_points2');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.wallsurface_pointgrid');

-- sunpoint.
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.sun_positions');
SELECT $$$SCHEMA$$$.dropfunction('$$$SCHEMA$$$.sunpoints');

-- utility
DROP FUNCTION IF EXISTS $$$SCHEMA$$$.dropfunction(text);
