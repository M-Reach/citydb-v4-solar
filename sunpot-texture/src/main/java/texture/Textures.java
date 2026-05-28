/*
 * CityDB v4 Solar - Solar Potential Analysis for CityGML Semantic 3D City Models
 * Copyright (C) 2015-2026 Chair of Geoinformatics, Technical University of Munich (TUM)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Authors:
 *   - Bruno Willenborg
 *   - Maximilian Sindram
 *   - Thomas H. Kolbe (thomas.kolbe@tum.de)
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 */
package texture;

import db.DBController;
import org.citydb.api.log.LogLevel;
import org.postgis.PGgeometry;
import texture.classification.ClassificationStrategy;
import texture.extrapolation.ExtrapolationStrategy;
import texture.interpolation.InterpolationStrategy;
import texture.worker.TextureWorkerFactory;
import texture.worker.TextureWorkerPool;
import util.Constants;
import util.ErrorHandler;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Parallel texture generation. Writes textures to 3DCiytDB
 */
public class Textures implements Constants {

    // private fields -----------------------------------------------------------
    private TextureWorkerFactory textureWorkerFactory;
    private TextureWorkerPool textureWorkerPool;

    private int poolsizeMax = Runtime.getRuntime().availableProcessors();
    private int poolsizeMin = poolsizeMax;
    private int queueSize = 1000;

    private Connection con;
    private InterpolationStrategy interpolationStrategy = null;
    private ClassificationStrategy classificationStrategy = null;
    private ExtrapolationStrategy extrapolationStrategy = null;

    private String theme = "default";

    // logging
    private final Timer timer = new Timer();
    private final Timer logTimer = new Timer();
    private int cntSurfacesTotal = 0;
    private int cntSurfaces = 0;

    private final SunPotLogger spl = SunPotLogger.getInstance();

    // Constructor --------------------------------------------------------------

    /**
     * @param theme
     * @param interpolationStrategy
     * @param extrapolationStrategy
     * @param classificationStrategy
     */
    public Textures(String theme, InterpolationStrategy interpolationStrategy,
                    ExtrapolationStrategy extrapolationStrategy,
                    ClassificationStrategy classificationStrategy) {
        super();
        this.theme = theme;
        this.interpolationStrategy = interpolationStrategy;
        this.extrapolationStrategy = extrapolationStrategy;
        this.classificationStrategy = classificationStrategy;

    }

    // public methods -----------------------------------------------------------

    /**
     * Call method to start (month). This method builds up the worker pool and the
     * worker factory to do the parallel interpolation and classification.
     *
     * @param con
     * @param rs
     */
    public void readTexturesMonth(Connection con, ResultSet rs) {
        textureWorkerFactory = new TextureWorkerFactory();
        textureWorkerPool = new TextureWorkerPool(poolsizeMin, poolsizeMax,
          textureWorkerFactory, queueSize);
        readTextures(con, rs);
    }

    /**
     * Call method to start (year). This method builds up the worker pool and the
     * worker factory to do the parallel interpolation and classification.
     *
     * @param con
     * @param rs
     */
    public void readTexturesYear(Connection con, ResultSet rs) {
        textureWorkerFactory = new TextureWorkerFactory();
        textureWorkerPool = new TextureWorkerPool(poolsizeMin, poolsizeMax,
          textureWorkerFactory, queueSize);
        readTextures(con, rs);
    }

    public TextureWorkerFactory getTextureWorkerFactory() {
        return textureWorkerFactory;
    }

    public TextureWorkerPool getTextureWorkerPool() {
        return textureWorkerPool;
    }

    public int getPoolsizeMax() {
        return poolsizeMax;
    }

    public int getPoolsizeMin() {
        return poolsizeMin;
    }

    public int getQueueSize() {
        return queueSize;
    }

    public Connection getCon() {
        return con;
    }

    public void setTextureWorkerFactory(
      TextureWorkerFactory textureWorkerFactory) {
        this.textureWorkerFactory = textureWorkerFactory;
    }

    public void setTextureWorkerPool(TextureWorkerPool textureWorkerPool) {
        this.textureWorkerPool = textureWorkerPool;
    }

    public void setPoolsizeMax(int poolsizeMax) {
        this.poolsizeMax = poolsizeMax;
    }

    public void setPoolsizeMin(int poolsizeMin) {
        this.poolsizeMin = poolsizeMin;
    }

    public void setQueueSize(int queueSize) {
        this.queueSize = queueSize;
    }

    public void setCon(Connection con) {
        this.con = con;
    }

    // private methods ----------------------------------------------------------
    private void writeApperanceTableDB(Connection con, int buildingId,
                                       int appearanceId) {
        try {
            PreparedStatement ps = con.prepareStatement(
              "INSERT INTO citydb.appearance  (id, gmlid, theme, cityobject_id) VALUES (?, ?, ?, ?)");
            ps.setInt(1, appearanceId);
            ps.setString(2, "UUID_" + UUID.randomUUID().toString());
            ps.setString(3, theme);
            ps.setInt(4, buildingId);
            ps.execute();
            con.commit();
            ps.close();
        } catch (Exception e) {
            spl.error("writeApperrance: " + e.getMessage());
        }
    }

    /**
     * Reads all input values to instantiate <code>Texture</code> and adds the
     * workItem (<code>Texture</code>) to the worker pool.
     *
     * @param con
     * @param rs
     */
    private void readTextures(Connection con, ResultSet rs) {

        // Thread for filling work queue
        Thread t = new Thread(new Runnable() {

            @Override
            public void run() {

                int rssize = DBController.countRowsResultSet(rs);
                cntSurfacesTotal = rssize;

                int surface_id = -1;
                int buildingId = -1;
                int imax;
                int jmax;
                PGgeometry textureCoordinates;
                Texture texture = null;
                int appearanceId = -1;

                try {

                    while (texture != null && texture.getSurface_id() != surface_id
                      || rs.next()) {

                        if (rs.getInt(8) != buildingId) {
                            appearanceId = DBController.getNextVal(con,
                              "citydb.tex_image_seq");
                            writeApperanceTableDB(con, rs.getInt(8), appearanceId);
                            buildingId = rs.getInt(8);
                        }

                        surface_id = rs.getInt(1);
                        imax = rs.getInt(4);
                        jmax = rs.getInt(5);
                        textureCoordinates = (PGgeometry) rs.getObject(6);
                        // create Texture
                        texture = new Texture(surface_id, imax, jmax, textureCoordinates,
                          appearanceId);

                        do {
                            // read points

                            // grid generation
                            texture.initialPoints[rs.getInt(3)][rs.getInt(2)] = rs
                              .getDouble(7);

                            // move cursor forward
                            if (rs.getRow() == rssize)
                                break;
                            rs.next();
                            surface_id = rs.getInt(1);

                        } while (texture.getSurface_id() == surface_id);

                        // add to worker pool
                        // spl.debug(
                        // String.format( "Added Surface %d to queue.", surface_id ) );

                        cntSurfaces++;
                        texture.setInterpolationStrategy(interpolationStrategy.clone());
                        texture.setExtrapolationStrategy(extrapolationStrategy.clone());
                        texture.setClassStrategy(classificationStrategy.clone());
                        textureWorkerPool.addWork(texture);
                    }

                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e, "Texture");
                }
            }
        });

        // Start work queue thread
        timer.start();
        textureWorkerPool.prestartCoreWorkers();

        t.setName("TextureGenerationPool");
        t.start();
        logTimer.start();

        // wait and print status while work queue is fed
        while (t.isAlive() || !textureWorkerPool.getWorkQueue().isEmpty()) {
            printStatus();
            try {
                Thread.sleep(Constants.DEFAULT_POOL_SLEEP_TIME_MS);
            } catch (InterruptedException e) {
                spl.log(LogLevel.ERROR, "InterruptedException", e);
            }
        }

        try {
            textureWorkerPool.shutdownAndWait();
            try {
                con.commit();
                DBController.closeRsStmt(rs);
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
            }
        } catch (InterruptedException e) {
            spl.log(LogLevel.ERROR, "InterruptedException", e);
        }
        printStatus();
    }

    private void printStatus() {

        if (logTimer
          .timeElapsed() >= Constants.DEFAULT_INTERSECTION_STATS_LOG_INTERVAL) {

            StringBuilder stb = new StringBuilder();

            stb.append("-- Texture generation status ------------------------\n");

            if (textureWorkerPool != null) {

                int queueSize = textureWorkerPool.getWorkQueue().size();
                int poolSize = textureWorkerPool.getPoolSize();
                int surfacesCompleted = cntSurfaces - queueSize - poolSize;

                stb.append("QueueSize\t\t" + queueSize + System.lineSeparator());
                stb.append("PoolSize\t\t" + poolSize + System.lineSeparator());

                stb.append("Surfaces completed\t" + surfacesCompleted + " / "
                  + cntSurfacesTotal + System.lineSeparator());

                stb.append(String.format("Progress\t\t%-6.3f %%\n",
                  (double) surfacesCompleted / cntSurfacesTotal * 100.));
            }

            stb.append("Time elapsed\t\t" + timer.printTimeElapsed());

            spl.info(stb.toString());
            logTimer.start();
        }
    }
}
