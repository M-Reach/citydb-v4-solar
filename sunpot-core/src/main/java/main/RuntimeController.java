package main;

import calibration.Calibration;
import calibration.CalibrationData;
import calibration.TableCalibrationValues;
import calibration.source.CSVData;
import calibration.source.CSVNASAData;
import calibration.source.DataSource;
import cluster.NodeTypes;
import cluster.ProcessingStatus;
import config.ShadowingFeature;
import config.ShadowingFeatureType;
import config.SunpotConfig;
import db.DBController;
import db.DBSchemaName;
import db.DatabaseVersion;
import db.SQLReader;
import geometry.BBox;
import geometry.pointgrid.PointGrid;
import geometry.sky.hemisphere.Hemisphere;
import geometry.sky.sun.Sun;
import geometry.surface.Surface;
import geometry.surface.Surfaces;
import intersection.IntersectionGeometries;
import intersection.PointBelowTINCleaner;
import org.postgis.PGbox2d;
import result.aggregation.PointResultProcessorTexture;
import result.aggregation.ResultProcessor;
import result.aggregation.ResultProcessorContext;
import result.aggregation.radiation.RadiationBuildingResultProcessor;
import result.aggregation.radiation.RadiationSurfaceResultProcessor;
import result.aggregation.svf.SVFBuildingResultProcessor;
import result.aggregation.svf.SVFSurfaceResultProcessor;
import tiling.TileContainer;
import tiling.TileManager;
import util.ErrorHandler;
import util.FilePath;
import util.Timer;
import util.log.MemoryLogUtil;
import util.log.SunPotLogger;
import worker.Producer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Timestamp;

public class RuntimeController {

    private SunpotConfig sunpotConfig;

    // Init classes
    private Sun sun;
    private Hemisphere hemisphere;
    private TileManager tilemanager;
    private final SunPotLogger spl = SunPotLogger.getInstance();

    // public methods -------------------------------------------------------------------
    public void run() {

        // Validate configuration -------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        sunpotConfig.marshal(baos);
        spl.info(baos.toString());
        validateSunpotConfig();

        // check if SFCGAL is available on DB -------------------------------------------
        // checkDBVersion();

        // Initialize logging -----------------------------------------------------------
        spl.addFileHandler(sunpotConfig.isTimeStampLog());          // THIS inits Nodetype!!
        Timer timerAll = Timer.getInstance();
        spl.info(new Timestamp(new java.util.Date().getTime()).toString());
        spl.setLevel(sunpotConfig.getLogLevel());
        spl.info(getSystemResoucesInfo(sunpotConfig));

        // Set db schema name -----------------------------------------------------------
        // Print Nodetype & schema name -------------------------------------------------
        StringBuilder stb = new StringBuilder();
        stb.append("Nodetype:\t\t").append(DBSchemaName.getInstance().nodeType()).append("\n");
        stb.append("Schema name:\t").append(DBSchemaName.getInstance().dbSchemaName());
        spl.info(stb.toString());

        // Init sun, hemisphere, pointgrid, tile manager --------------------------------
        init();

        // db scripts -------------------------------------------------------------------
        // Master node OR Worker Node ?
        if (DBSchemaName.getInstance().nodeType() == NodeTypes.MASTER) {
            spl.info("Executing DB scripts for MASTER node (sun, hemisphere, pointgrid, dgm)...");
            setupDBMaster();
            spl.info("Executing DB scripts for MASTER node (sun, hemisphere, pointgrid, dgm)...done!");
        } else {
            // Nodetype = WORKER
            spl.info("Looking for tiles...");
            Connection con = DBController.getConnection();
            BBox bboxFullExtent = TileManager.getBBoxFullExtent(con, sunpotConfig.getCalcGMLIDs());
            tilemanager = new TileManager(sunpotConfig.getSRID(), sunpotConfig.getTilelength(),
              sunpotConfig.getDgmLength(), bboxFullExtent);

            // Exit, if no tiles are available for calculation.
            if (!tilemanager.hasNextTile()) {
                // All tiles completed
                if (tilemanager.isComplete(con)) {
                    spl.info("Looking for tiles...done!");
                    spl.info("All tiles completed!");
                    spl.info(tilemanager.tilingReport(con));
                    DBController.close(con);
                    System.exit(0);
                }

                // Not all tiles completed.
                spl.info("Looking for tiles...done!");
                spl.info("No tiles available for calculation, but not completed.");
                spl.info(tilemanager.tilingReport(con));
                DBController.close(con);
                System.exit(2);
            }

            spl.info("Looking for tiles...done!");

            DBController.close(con);
            spl.info("Executing DB scripts for WORKER node (pointgrid)...");
            setupDBWorker();
            spl.info("Executing DB scripts for WORKER node (pointgrid)...done!");
        }

        // prepare Tiling ---------------------------------------------------------------
        if (DBSchemaName.getInstance().nodeType() == NodeTypes.MASTER) {
            createTiling();
        }

        // perform NASA calibration -----------------------------------------------------
        if (DBSchemaName.getInstance().nodeType() == NodeTypes.MASTER) {
            spl.info("Performing NASA calibration...");
            Timer timerCalibration = Timer.getInstance();
            doCalibration();
            spl.info("Performing NASA calibration...done!\t"
              + timerCalibration.printTimeElapsed());
        }

        // Set MASTER schema -> READY ---------------------------------------------------
        if (DBSchemaName.getInstance().nodeType() == NodeTypes.MASTER) {
            Connection con = DBController.getConnection();
            setMasterSchemaReady(con);
            DBController.close(con);
        }

        // read from db -----------------------------------------------------------------
        spl.info("Reading sun, hemisphere from DB...");
        readFromDB();
        spl.info("Reading sun, hemisphere from DB...done!");

        // intersection -----------------------------------------------------------------
        spl.info("Performing intersection...");
        Timer timerIntersection = Timer.getInstance();
        intersection();
        spl.info("Performing intersection...done!\t\t"
          + timerIntersection.printTimeElapsed());

        // after intersection -----------------------------------------------------------
        if (DBSchemaName.getInstance().nodeType() == NodeTypes.MASTER) {
            afterIntersection();
        }

        // Ende -------------------------------------------------------------------------
        spl.info("Total time elapsed\t\t" + timerAll.printTimeElapsed());
        spl.info("All tiles completed!");
    }

    // private methods ------------------------------------------------------------------
    private void checkDBVersion() {
        Connection con = DBController.getConnection();
        spl.info("Checking database features...");

        // check if database has sfcgal running
        DatabaseVersion dbv = new DatabaseVersion();

        // check if Postgis is available
        if (dbv.isPostGISPresent()) {
            // check if scfgal is available and enabled
            if (!dbv.isSFCGALPresent()) {
                // try to setup and enable SFCGAL
                if (dbv.setupSFCGAL()) {
                    if (dbv.changeBackendTo("sfcgal")) {
                        spl.info("SFCGAL successfully enabled!");
                    }
                } else {
                    spl.error("SFCGAL could not be enabled!");
                    System.exit(1);
                }
            }
        } else {
            // PostGIS is not installed, try to install ist
            spl.error("PostGIS is not installed.");
            System.exit(1);
        }
        spl.info("SFGCAL version installed:\t" + dbv.SFCGALVersion());
        DBController.close(con);
        spl.info("Checking database features...done!");
    }

    private void init() {
        sun = new Sun(sunpotConfig.getSRID(), sunpotConfig.getLAT(),
          sunpotConfig.getLON(), sunpotConfig.getYear(),
          sunpotConfig.isLeapYear(), sunpotConfig.getStepDays(),
          sunpotConfig.getStepHours(), sunpotConfig.getTimezone(),
          sunpotConfig.getSunPointDistance());

        hemisphere = new Hemisphere(sunpotConfig.getSRID(),
          sunpotConfig.getStepAzimut(), sunpotConfig.getStepZenit(),
          sunpotConfig.getHemispherePointDistance(),
          sunpotConfig.getAngleOffset());
    }

    /**
     * Full setup of a 3DCityDB
     */
    private void setupDBMaster() {
        Connection con = DBController.getConnection();

        // vacuum 3DCityDB
        DBController.vacuum(con);

        // create schema
        DBController.createSchema(con, DBSchemaName.MASTER_SCHEMA_NAME);

        // Create schema status table ---------------------------------------------------
        String schemaStatusSQl =
          "DROP TABLE IF EXISTS " + DBSchemaName.MASTER_SCHEMA_NAME + ".schema_status; " +
            "CREATE TABLE " + DBSchemaName.MASTER_SCHEMA_NAME +
            ".schema_status AS SELECT 0 status;";

        DBController.execute(con, schemaStatusSQl);

        // Calibration
        TableCalibrationValues TableCalibrationVals = new TableCalibrationValues();
        TableCalibrationVals.makeCalibarionValues(con);

        // create tables, functions for sun and hemisphere
        sun.createTable(con);
        hemisphere.createTable(con);
        sun.setupDB(con);
        hemisphere.setupDB(con);

        // Create Hemisphere and sun and read both from DB
        hemisphere.makeHemisphere(con);
        sun.makeSunpoints(con);
        sun.readSun(con);

        // create table tilingbboxes
        DBController.execute(con,
          SQLReader.readSQLFile(FilePath.CREATE_TABLE_tilingbboxes, DBSchemaName.MASTER_SCHEMA_NAME));

        Object[] args = {"tilingbboxes", "surfacegeom", sunpotConfig.getSRID()};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args);

        Object[] args2 = {"tilingbboxes", "intergeom", sunpotConfig.getSRID()};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args2);

        Object[] args4 = {"tilingbboxes", "dgmgeom", sunpotConfig.getSRID()};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args4);

        // Wall and RoofPoint sequences
        // setup sequences
        DBController.executeUpdate(con, SQLReader
          .readSQLFile(FilePath.CREATE_SEQUENCE_wallpoint_wp_id.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
        DBController.executeUpdate(con, SQLReader
          .readSQLFile(FilePath.CREATE_SEQUENCE_roofpoint_rp_id.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

        // Create table results_points
        DBController.execute(con,
          SQLReader.readSQLFile(FilePath.CREATE_TABLE_results_points, DBSchemaName.MASTER_SCHEMA_NAME));
        Object[] args3 = {"results_points", "geom", sunpotConfig.getSRID()};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args3);

        // Create views
        DBController.execute(con,
          SQLReader.readSQLFile(FilePath.CREATE_VIEW_results_points_gmlid, DBSchemaName.MASTER_SCHEMA_NAME));

        DBController.execute(con, SQLReader
          .readSQLFile(FilePath.CREATE_VIEW_results_points_gmlid_year, DBSchemaName.MASTER_SCHEMA_NAME));

        // create table triangles
        if (sunpotConfig.isWriteTriangles()) {
            String createTable = "DROP TABLE IF EXISTS " + DBSchemaName.MASTER_SCHEMA_NAME + ".triangles; "
              + "CREATE TABLE " + DBSchemaName.MASTER_SCHEMA_NAME + ".triangles (id SERIAL PRIMARY KEY, surface_id integer, " +
              "tile_id integer, type varchar(80), geom geometry(polygonz,"
              + sunpotConfig.getSRID() + "));";
            DBController.executeUpdate(con, createTable);
        }

        // setup db surfaces
        if (sunpotConfig.isWriteSurfaces()) {
            Surfaces.createTableSurfaces(con);
        }

        // Create tables for DGM --------------------------------------------------------
        if (sunpotConfig.getShadowingFeatureTypes().contains(ShadowingFeatureType.DGM))
            dgmSetup();

        DBController.close(con);
        setupDBWorker();
    }

    /**
     * Setup of a 3DCityDB for a Worker node: Create WORKER schema, tables and functions.
     */
    private void setupDBWorker() {
        Connection con = DBController.getConnection();

        // Create Schema
        DBController.createSchema(DBSchemaName.getInstance().dbSchemaName());

        // setup db functions -----------------------------------------------------------
        PointGrid.setupDB(con);
        DBController.execute(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_texture_coordinates, DBSchemaName.getInstance().dbSchemaName()));

        DBController.close(con);
    }

    /**
     * Realized DGM support. Creates the required tables, and functions, adds content and creates indices.
     */
    private void dgmSetup() {
        Connection con = DBController.getConnection();

        spl.info("Creating DGM tables...");
        Timer timerDGM = Timer.getInstance();

        // Check, if SFCGAL is present and get PostGIS version
        DatabaseVersion dbv = new DatabaseVersion();
        String postGISMayorVersion = null;

        // Try to setup SFCGAL, if not present
        if (!dbv.isSFCGALPresent()) {
            dbv.setupSFCGAL();
        }

        if (dbv.isSFCGALPresent()) {
            postGISMayorVersion = dbv.postGISMajorVersion();
        } else {
            spl.error("SFCGAL is not present. This is required for DGM support.");
            System.exit(1);
        }

        // Add dgm table
        String sqlCreateTableDGM = "DROP table if exists " + DBSchemaName.MASTER_SCHEMA_NAME + ".dgm;"
          + "CREATE TABLE " +
          DBSchemaName.MASTER_SCHEMA_NAME + ".dgm ( id SERIAL, surface_geometry_id int, geom geometry(POINTZ," +
          sunpotConfig.getSRID() + "));";

        DBController.executeUpdate(con, sqlCreateTableDGM);

        // Add points to DGMTable
        String[] gmlidsArray = null;
        for (ShadowingFeature sf : sunpotConfig.getShadowingFeatures()) {
            if (sf.getType() == ShadowingFeatureType.DGM) {
                gmlidsArray = new String[sf.getGmlids().size()];
                gmlidsArray = sf.getGmlids().toArray(gmlidsArray);
            }
        }

        Object[] argsDGM_GMLIDs = {gmlidsArray};
        DBController.executePreparedUpdate(con, SQLReader.readSQLFile(FilePath.INSERT_INTO_DGM,
          DBSchemaName.MASTER_SCHEMA_NAME), argsDGM_GMLIDs);

        // Pk and Incides, Vaccum
        String sqlPk = "ALTER TABLE " + DBSchemaName.MASTER_SCHEMA_NAME +
          ".dgm ADD CONSTRAINT dgm_pk PRIMARY KEY(id, surface_geometry_id);";
        DBController.executeUpdate(con, sqlPk);

        String sqlSpatialIndex = "CREATE INDEX dgm_geom_gist2d ON " + DBSchemaName.MASTER_SCHEMA_NAME +
          ".dgm USING GIST (geom); ";
        DBController.executeUpdate(con, sqlSpatialIndex);

        DBController.vacuumTable(DBSchemaName.MASTER_SCHEMA_NAME, "dgm");

        spl.info("Creating DGM tables...done!\t" + timerDGM.printTimeElapsed());
        DBController.close(con);
    }

    private void readFromDB() {
        Connection con = DBController.getConnection();
        sun.readSun(con);
        hemisphere.readHemisphere(con);
        DBController.close(con);
    }

    /**
     * Performs calibration with NASA data for the given LAT/LON position
     */
    private void doCalibration() {
        Connection con = DBController.getConnection();
//    calibrationNASA.run(con, sun);

        DataSource dataSource = sunpotConfig.getDataSource();
        CalibrationData calibrationData = null;
        if (dataSource == DataSource.CSVNASA) {
            calibrationData = new CSVNASAData(sun.getLatitude(), sun.getLongitude());
        }
        if (dataSource == DataSource.CSV) {
            calibrationData = new CSVData(sunpotConfig.getCsvPath());
        }

        Calibration calib = new Calibration(sunpotConfig.getTransmissivityInitialValues(),
          sunpotConfig.getTolerancePercent());
        calib.setParameterObtainMethod(calibrationData);
        calib.loadParameters();
        calib.runCalibration(sun, con);

//        // validate calibration
//        double tolerance = 0.01;
//        spl.info("Validating calibration...");
//        boolean isValid = false;
//        try {
//            isValid = calibrationNASA.isValidCalibration(con, tolerance);
//        } catch (InvalidNASACalibrationException e) {
//            spl.log(LogLevel.WARN, "Cannot perform calibration with NASA data", e);
//        }
//
//        spl.info("NASA calibration is valid for tolerance " + tolerance + " ?"
//                + (isValid ? "\tYES!" : "\tNO!"));
//        spl.info("Validating calibration...done!");

        DBController.close(con);
    }

    /**
     * Performing the tiled calculation and aggregation
     *
     * @throws SQLException
     */
    private void intersection() {

        Connection con;

        int maxRetries = 10;
        int nTilesDone = 0;
        int forceGCafterNTiles = 5;

        // Loop over tiles --------------------------------------------------------------
        while (tilemanager.hasNextTile()) {
            con = DBController.getConnection();

            // get a new Tile, if fails, wait and retry ---------------------------------
            TileContainer currentTile = tilemanager.getNextTile(con);

            if (currentTile == null) {
                // If getting new tiles fails maxRetries times, then exit.
                if (maxRetries <= 0) {
                    spl.info("Failed getting new tile from DB, after " + maxRetries + " retries.");
                    spl.info(tilemanager.tilingReport(con));
                    DBController.close(con);
                    System.exit(3);
                }

                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                maxRetries--;
                continue;
            }

            // Print tiling information
            spl.info(tilemanager.tilingReport(con));

            try {

                // log current Tile ---------------------------------------------------------
                Timer timerTile = Timer.getInstance();
                StringBuilder stb = new StringBuilder();
                stb.append("-- Starting new Tile ---------------------------------------\n")
                  .append(currentTile.toString());
                spl.info(stb.toString());
                spl.debug("Memory usage:\t\t" + MemoryLogUtil.usedMemoryString());

                // make point grid for current tile -----------------------------------------
                spl.info("Creating pointgrid...");
                Timer timerPointgrid = Timer.getInstance();

                PointGrid pointgrid = new PointGrid(sunpotConfig.getSRID(),
                  sunpotConfig.getGridPointDistance(), sunpotConfig.getGridPointOffset());
                pointgrid.cleanup(con);

                if (sunpotConfig.isReadWalls()) {
                    pointgrid.makeWallPoints(con, currentTile.getId(), sunpotConfig.getCalcGMLIDs());
                } else {
                    DBController.executeUpdate(con,
                      pointgrid.getSQLCreateTableWallSurface());
                    DBController.executeUpdate(con,
                      pointgrid.getSQLCreateTableWallPoint());
                }

                if (sunpotConfig.isReadRoofs()) {
                    pointgrid.makeRoofPoints(con, currentTile.getId(), sunpotConfig.getCalcGMLIDs());
                } else {
                    DBController.executeUpdate(con,
                      pointgrid.getSQLCreateTableRoofSurface());
                    DBController.executeUpdate(con,
                      pointgrid.getSQLCreateTableRoofPoint());
                }

                spl.info("Creating pointgrid...done!\t" + timerPointgrid.printTimeElapsed());

                // print SQL warnings from point grid creation
                try {
                    SQLWarning warn = con.getWarnings();
                    if (warn != null) {
                        spl.debug("== SQL WARININGS ==========================");
                        warn.forEach(w -> spl.debug(w.getMessage()));
                        spl.debug("== SQL WARININGS ==========================");
                    }
                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e);
                }

                DBController.close(con);

                // read surfaces --------------------------------------------------------
                spl.info("Read surfaces from DB...");
                con = DBController.getConnection();
                Timer timeReadSurfacesFromDB = Timer.getInstance();
                Surfaces surfaces = new Surfaces();
                surfaces.readSurfaces(con, sunpotConfig.isReadWalls(), sunpotConfig.isReadRoofs());
                spl.debug("Memory usage:\t\t" + MemoryLogUtil.usedMemoryString());
                spl.info("Read surfaces from DB...done!\t" + timeReadSurfacesFromDB.printTimeElapsed());
                DBController.close(con);

                // read intersection geometries -----------------------------------------
                con = DBController.getConnection();
                if (surfaces.getSurfaces().size() > 0) {

                    long nBuildings = surfaces.getSurfaces().parallelStream()
                      .mapToInt(Surface::getBuildingRootId)
                      .distinct()
                      .count();

                    spl.info("This tile contains " + nBuildings + " buildings and " + surfaces.getSurfaces().size() +
                      " surfaces.");

                    spl.info("Read intersection geometries...");
                    Timer timerReadIntersGeom = Timer.getInstance();

                    // create new intersection geometries
                    IntersectionGeometries inters_geom = new IntersectionGeometries(sunpotConfig, currentTile);

                    // If TIN exists, delete points below TIN
                    if (sunpotConfig.getShadowingFeatureTypes().contains(ShadowingFeatureType.TIN)) {

                        // read TIN to intersgeom
                        for (ShadowingFeature sf : sunpotConfig.getShadowingFeatures()) {
                            if (sf.getType() == ShadowingFeatureType.TIN) {
                                inters_geom.readIntersectionGeometries(con, sf);
                            }
                        }

                        // initialize octree for intersection geometries
                        inters_geom.initIndices(true);

                        // remove points below TIN
                        spl.info("Removing points below terrain...");
                        Timer timerRemovePointsBelowTerrain = Timer.getInstance();
                        PGbox2d bbox_intersectionTile = currentTile.getIntersectionTile().getBbox()
                          .getPGbox2d();
                        PointBelowTINCleaner pbTINCleaner = new PointBelowTINCleaner();
                        pbTINCleaner.clean(surfaces, inters_geom, bbox_intersectionTile);
                        spl.debug("Memory usage:\t\t" + MemoryLogUtil.usedMemoryString());
                        spl.info("Removing points below terrain...done!\t" + timerRemovePointsBelowTerrain.printTimeElapsed());
                    }

                    // read intersection geometries
                    inters_geom = new IntersectionGeometries(sunpotConfig, currentTile);
                    for (ShadowingFeature sf : sunpotConfig.getShadowingFeatures()) {
                        inters_geom.readIntersectionGeometries(con, sf);
                    }

                    if (sunpotConfig.isWriteStats()) {
                        try {
                            inters_geom.writeTriangleStats("./", ";");
                        } catch (IOException e) {
                            spl.warn("Error writing triangle stats to csv.");
                        }
                    }

                    DBController.close(con);

                    // initialize octree for intersection geometries
                    spl.info("Indexing...");
                    Timer timerIndexing = Timer.getInstance();
                    inters_geom.initIndices(false);
                    spl.debug("Memory usage:\t\t" + MemoryLogUtil.usedMemoryString());
                    spl.info("Indexing...done!\t" + timerIndexing.printTimeElapsed());
                    spl.info("Read intersection geometries...done!\t" + timerReadIntersGeom.printTimeElapsed());

                    // perform intersection for current tile
                    spl.info("Performing ray-tracing...");
                    Timer timerIntersectionTile = Timer.getInstance();
                    Producer producer = new Producer(surfaces, sun, hemisphere, inters_geom,
                      sunpotConfig.getCorePoolSize(), sunpotConfig.getMaxPoolSize(),
                      sunpotConfig.getPoolSizeAdaptionStrategy(),
                      sunpotConfig.getQueueSize());
                    producer.startProduction();

                    spl.debug("Memory usage:\t\t" + MemoryLogUtil.usedMemoryString());
                    spl.info("Performing ray-tracing...done!\t" + timerIntersectionTile.printTimeElapsed());

                    // write triangles to DB?
                    if (sunpotConfig.isWriteTriangles()) {
                        con = DBController.getConnection();
                        inters_geom.writeTriangles(con);
                        DBController.close(con);
                    }

                    // write surface info to DB?
                    if (sunpotConfig.isWriteSurfaces()) {
                        con = DBController.getConnection();
                        spl.info("Writing surface info to DB...");
                        surfaces.writeSurfacesToDB(con);
                        spl.info("Writing surface info to DB...done!");
                        DBController.close(con);
                    }

                    // aggregate results and write to DB ------------------------------------
                    // apply aggregation strategies -----------------------------------------
                    // execute all strategies
                    ResultProcessorContext resultProcessorContext = new ResultProcessorContext();
                    setupAggregationStrategies(resultProcessorContext, surfaces);
                    resultProcessorContext.run();
                    spl.debug("Memory usage:\t\t" + MemoryLogUtil.usedMemoryString());

                    // Finalization ---------------------------------------------------------
                    // write tile status info to database
                    con = DBController.getConnection();
                    currentTile.setProcessingStatus(con, ProcessingStatus.DONE, false);
                    spl.info("Tile " + currentTile.getId() + " has been calculated!\t"
                      + timerTile.printTimeElapsed());
                    DBController.close(con);
                } else {
                    con = DBController.getConnection();
                    currentTile.setProcessingStatus(con, ProcessingStatus.EMPTY, false);
                    spl.info("Tile " + currentTile.getId() + " is empty!\t" + timerTile.printTimeElapsed());
                    DBController.close(con);
                }

            } catch (Error e) {

                // Set current tile to failed
                con = DBController.getConnection();
                currentTile.setProcessingStatus(con, ProcessingStatus.FAILED, true);

                // Log Error/Exception
                StringBuilder stb = new StringBuilder();
                stb.append("A Runtime Exception occurred! Tile ")
                  .append(currentTile.getId())
                  .append(" set to failed.\n\n")
                  .append(ErrorHandler.stackTraceAsString(e));

                spl.error(stb.toString());
                DBController.close(con);

                // Exit
                System.exit(4);

            } catch (Exception e) {
                // Set current tile to failed
                con = DBController.getConnection();
                currentTile.setProcessingStatus(con, ProcessingStatus.FAILED, true);

                // Log Exception
                StringBuilder stb = new StringBuilder();
                stb.append("A Runtime Exception occurred! Tile ")
                  .append(currentTile.getId())
                  .append(" set to failed.\n\n")
                  .append(ErrorHandler.stackTraceAsString(e));

                spl.error(stb.toString());
                DBController.close(con);
            }
            // next tile
            nTilesDone++;

            // Fogce GC after nTiles
            if (nTilesDone % forceGCafterNTiles == 0) {
                spl.info("Forceing GC after " + forceGCafterNTiles + " tiles...");
                Timer t = Timer.getInstance();
                System.gc();
                spl.info("Forceing GC after " + forceGCafterNTiles + " tiles...done! " + t.printTimeElapsed());
            }
        }

        // If master node, no Tiles ready for computation and not all tiles done, wait until all tiles are complete
        while (DBSchemaName.getInstance().nodeType() == NodeTypes.MASTER
          && !tilemanager.hasNextTile() && !tilemanager.isComplete()) {

            con = DBController.getConnection();
            spl.info("MASTER node waiting for all worker tiles to complete...");
            spl.info(tilemanager.tilingReport(con));
            DBController.close(con);

            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // At this point all tiles are done on MASTER!
        con = DBController.getConnection();
        spl.info(tilemanager.tilingReport(con));
        DBController.close(con);
    }

    /**
     * Finalizes intersection, run after all Tiles have been completed.
     */
    private void afterIntersection() {
        Connection con = DBController.getConnection();
        spl.info("Finalizing point results table ...");
        Timer timerAfterIntersection = Timer.getInstance();


        // Update and drop temp cols
        spl.info("Updating point results...");
        Timer timerUpdate = Timer.getInstance();

        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.UPDATE_TABLE_results_points, DBSchemaName.MASTER_SCHEMA_NAME)
        );
        spl.info("Updating point results...done!\t" + timerUpdate.printTimeElapsed());

        // Index point results table
        spl.info("Indexing point results...");
        Timer timerIndexing = Timer.getInstance();
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.CREATE_INDEX_results_points, DBSchemaName.MASTER_SCHEMA_NAME));
        spl.info("Indexing point results...done!\t" + timerIndexing.printTimeElapsed());

        // Vacuum point results table
        spl.info("Vacuum point results...");
        Timer timerVacuum = Timer.getInstance();
        DBController.vacuumTable("sunpot", "results_points");
        spl.info("Vacuum point results...done!\t" + timerVacuum.printTimeElapsed());

        spl.info("Finalizing point results table ...done!\t"
          + timerAfterIntersection.printTimeElapsed());

        // Indices on surfaces table
        if (sunpotConfig.isWriteSurfaces()) {
            spl.info("Indexing surfaces...");
            Surfaces.createIndexSurfaces(con);
            spl.info("Indexing surfaces...done!");
        }

        spl.info(tilemanager.tilingReport(con));
        DBController.close(con);
    }

//    private void printStatsCurrentTile() {
//
//        // Print Info -------------------------------------------------------------
//        int pointcount = 0;
//        for (Surface s : surfaces.getSurfaces()) {
//            pointcount += s.getPoints().size();
//        }
//
//        StringBuilder stb = new StringBuilder();
//
//        stb.append("\n");
//        stb.append("-- Stats - Current Tile ------------------\n");
//        stb.append(
//                "Number of surfaces\t\t" + surfaces.getSurfaces().size() + "\n");
//        stb.append("Number of SurfacePoints\t\t" + pointcount + "\n");
//        stb.append("Number of SunPoints\t\t" + sun.getPoints().size() + "\n");
//        stb.append(
//                "Number of HemispherePoints\t" + hemisphere.getPoints().size() + "\n");
//        stb.append(
//                "Number of Triangles\t\t" + inters_geom.getTriangles().size() + "\n");
//        stb.append("------------------------------------------");
//
//        spl.info(stb.toString());
//
//    }

    private void setupAggregationStrategies(ResultProcessorContext resultProcessorContext, Surfaces surfaces) {
        // surfaces
        RadiationSurfaceResultProcessor surfaceResultProcessor = new RadiationSurfaceResultProcessor(
          surfaces);
        resultProcessorContext.add(surfaceResultProcessor);

        SVFSurfaceResultProcessor svfResultProcessor = new SVFSurfaceResultProcessor(
          surfaces);
        resultProcessorContext.add(svfResultProcessor);

        // buildings
        RadiationBuildingResultProcessor buildingradResultProcessor = new RadiationBuildingResultProcessor(
          surfaces);
        resultProcessorContext.add(buildingradResultProcessor);

        SVFBuildingResultProcessor svfBuildingResultProcessor = new SVFBuildingResultProcessor(
          surfaces);
        resultProcessorContext.add(svfBuildingResultProcessor);

        // Points for texture
        ResultProcessor resultProcessorPointsTexture = new PointResultProcessorTexture(
          surfaces);
        // Points without texture -- NOT USED
        // ResultProcessor resultProcessorPoints = new PointResultProcessor(
        // surfaces );

        resultProcessorContext.add(resultProcessorPointsTexture);
    }

    private void createTiling() {
        Connection con = DBController.getConnection();
        // initialize tilemanager and create tiling
        tilemanager = new TileManager(sunpotConfig.getSRID(), sunpotConfig.getTilelength(),
          sunpotConfig.getDgmLength(), con, sunpotConfig.getCalcGMLIDs());
        tilemanager.makeTiles();

        // Identify empty tiles
        try {
            for (TileContainer tileContainer : tilemanager.getTiles()) {
                tileContainer.isEmpty(sunpotConfig.getCalcGMLIDs(), con);
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }

        // write tiling information to DB
        tilemanager.writeTilesToDB(con);

        // Create tile_building table
        if (sunpotConfig.getTestrun() > 0) {
            Object args[] = {sunpotConfig.getTestrun()};
            DBController.executePreparedUpdate(con,
              SQLReader.readSQLFile(FilePath.CREATE_TABLE_TILE_BLDB_TESTRUN, DBSchemaName.MASTER_SCHEMA_NAME), args);
        } else {
            DBController.executeUpdate(con,
              SQLReader.readSQLFile(FilePath.CREATE_TABLE_TILE_BLDB, DBSchemaName.MASTER_SCHEMA_NAME));
        }
        spl.info(tilemanager.tilingReport(con));
        DBController.close(con);
    }

    private void validateSunpotConfig() {
        if (sunpotConfig == null) {
            spl.error("Configuration for RuntimeController may not be null!");
            System.exit(1);
        }

        // Try to validate, if fails, set SRID from DB
        if (!sunpotConfig.isValid()) {
            Integer sridNow = sunpotConfig.getSRID();
            sunpotConfig.setSRIDfromDB();
            spl.warn("SRID in Sunpot Config was changed from " + sridNow + " to "
              + sunpotConfig.getSRID() + " to match the 3DCityDBs SRID.");
        }

        if (!sunpotConfig.isValid()) {
            spl.error("Sunpot config appears to be invalid. Check config and retry!");
            System.exit(1);
        }
    }

    private void setMasterSchemaReady(Connection con) {
        // Set schema status ready ------------------------------------------------------
        String schemaStatusSQlReady =
          "update " + DBSchemaName.MASTER_SCHEMA_NAME
            + ".schema_status set status=1;";
        DBController.execute(con, schemaStatusSQlReady);
    }

    /**
     * Return info on System resources.
     *
     * @param spc
     * @return
     */
    private String getSystemResoucesInfo(SunpotConfig spc) {
        StringBuilder stb = new StringBuilder();

        int nCores = Runtime.getRuntime().availableProcessors();
        long totalHeap = Runtime.getRuntime().totalMemory();

        stb.append("-- System Resources Info --------------------------\n")
          .append("  nCores            ").append(nCores).append("\n")
          .append("  totalHeap         ").append(totalHeap).append("\n\n")
          .append("  maxPoolSize       ").append(spc.getMaxPoolSize()).append("\n")
          .append("  corePoolSize      ").append(spc.getCorePoolSize()).append("\n")
          .append("  queueSize         ").append(spc.getQueueSize()).append("\n")
          .append("  poolSizeStrategy  ").append(spc.getPoolSizeAdaptionStrategy()).append("\n")
          .append("----------------------------------------------------\n");
        return stb.toString();
    }


    // getter -------------------------------------------------------------------
    public SunpotConfig getSunpotConfig() {
        return sunpotConfig;
    }

    // setter -------------------------------------------------------------------
    public void setSunpotConfig(SunpotConfig sunpotConfig) {
        this.sunpotConfig = sunpotConfig;
    }
}
