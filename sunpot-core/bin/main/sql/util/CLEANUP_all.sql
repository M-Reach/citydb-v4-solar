-- Cleanup $$$SCHEMA$$$.PostgreSQL DB -----------------------------------------------
--    Removes all tables and owned sequences
-------------------------------------------------------------------------------
-- sunpoint
DROP TABLE IF EXISTS $$$SCHEMA$$$.hemisphere CASCADE;

-- hemisphere
DROP TABLE IF EXISTS $$$SCHEMA$$$.position_of_sun CASCADE;

-- calibration radiation
DROP TABLE IF EXISTS $$$SCHEMA$$$.radiation_values CASCADE;

-- pointgrid
DROP TABLE IF EXISTS $$$SCHEMA$$$.bbox_roof CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.bbox_wall CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.normalen CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.position_gird_roof CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.position_grid_wall CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.roofpoint CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.wallpoint CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.point_grid_wall CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.point_grid_roof CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.wallsurface CASCADE;
DROP TABLE IF EXISTS $$$SCHEMA$$$.roofsurface CASCADE;

-- intersection geometries
DROP TABLE IF EXISTS $$$SCHEMA$$$.triangles CASCADE;

-- tiling
DROP TABLE IF EXISTS $$$SCHEMA$$$.tilingbboxes CASCADE;

-- cleanup sequences ----------------------------------------------------------
DROP SEQUENCE if EXISTS sunpot.wallpoint_wp_id_seq CASCADE;
DROP SEQUENCE if EXISTS sunpot.roofpoint_rp_id_seq CASCADE;

-- cleanup functions ----------------------------------------------------------

-- pointgrid
DROP FUNCTION $$$SCHEMA$$$.create_triangles(geometry, integer);
DROP FUNCTION $$$SCHEMA$$$.flatroof_direction(bigint, geometry);
DROP FUNCTION $$$SCHEMA$$$.normalvector(geometry);
DROP FUNCTION $$$SCHEMA$$$.normalvector(bigint, geometry);
DROP FUNCTION $$$SCHEMA$$$.roof_points(geometry, geometry, bigint, double precision, double precision, double precision, double precision, integer, double precision, double precision, integer);
DROP FUNCTION $$$SCHEMA$$$.roof_points2(geometry, bigint, double precision, double precision, integer);
DROP FUNCTION $$$SCHEMA$$$.roofsurface_pointgrid(integer, double precision, integer, box2d, bigint[]);
DROP FUNCTION $$$SCHEMA$$$.wall_points(geometry, geometry, bigint, double precision, double precision, double precision, double precision, integer, double precision, double precision, integer);
DROP FUNCTION $$$SCHEMA$$$.wall_points2(geometry, bigint, double precision, double precision, integer);
DROP FUNCTION $$$SCHEMA$$$.wallsurface_pointgrid(integer, double precision, integer, box2d, bigint[]);

-- hemisphere
DROP FUNCTION $$$SCHEMA$$$.sky_halfdome(double precision, double precision, double precision, integer);

-- sunpoint  
DROP FUNCTION $$$SCHEMA$$$.sun_positions(integer, integer, integer, real, double precision, double precision, integer, double precision, double precision, double precision, double precision, double precision, integer);
DROP FUNCTION $$$SCHEMA$$$.sunpoints(integer, boolean, integer, real, double precision, double precision, integer, integer);
