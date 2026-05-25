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

-- tiling
DROP TABLE IF EXISTS $$$SCHEMA$$$.tilingbboxes CASCADE;