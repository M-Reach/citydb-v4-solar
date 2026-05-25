-- Cleanup $$$SCHEMA$$$.PostgreSQL DB -----------------------------------------------
--    Removes all tables and owned sequences for pointgrid creation
-------------------------------------------------------------------------------
TRUNCATE TABLE $$$SCHEMA$$$.bbox_roof CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.bbox_wall CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.normalen CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.roofpoint CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.wallpoint CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.point_grid_wall CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.point_grid_roof CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.wallsurface CASCADE;
TRUNCATE TABLE $$$SCHEMA$$$.roofsurface CASCADE;
