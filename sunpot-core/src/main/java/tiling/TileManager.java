package tiling;

import cluster.ProcessingStatus;
import cluster.WorkerInfo;
import com.sun.javafx.geom.Vec2d;
import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import db.util.ComparisonOperators;
import geometry.BBox;
import org.postgis.PGbox2d;
import util.ErrorHandler;
import util.FilePath;
import util.NumberFormatUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class TileManager {

    public final static int TILE_MAX_RETRIES = 10;

    private double tilelength;
    private double dgmlength;
    private int SRID = 0;
    private BBox bboxFullExtent;
    private List<TileContainer> tiles;

    private static final String ADD_TILEBBOX_tileingbboxes = SQLReader
      .readSQLFile(FilePath.INSERT_INTO_tilingbboxes.getPath(), DBSchemaName.MASTER_SCHEMA_NAME);

    public TileManager() {
    }

    /**
     * Initialize {@link TileManager} with a {@link BBox} of the full extent to be tiled.
     * Tiles are generated based on tilelength and dgmLength.
     *
     * @param SRID
     * @param tilelength     Length of a tile.
     * @param dgmlength      Length around tilelength, that will be loaded of the generalized terrain. See nDgmTiles() for more.
     * @param bboxFullExtent Extent of the area to be tiled. Should be greater than tileLength.
     */
    public TileManager(int SRID, double tilelength, double dgmlength, BBox bboxFullExtent) {
        this.SRID = SRID;
        this.tilelength = tilelength;
        this.dgmlength = dgmlength;
        this.bboxFullExtent = bboxFullExtent;
    }

    /**
     * Initialize {@link TileManager} with a {@link BBox} of the full extent to be tiled.
     * Tiles are generated based on tilelength and dgmLength.
     *
     * @param SRID
     * @param tilelength Length of a tile.
     * @param dgmlength  Length around tilelength, that will be loaded of the generalized terrain. See nDgmTiles() for more.
     * @param con        Connection for quering the extent to be tiled.
     *                   * @param calc_gmlids {@link ArrayList} of GMLIDs for selected for calculation.
     */
    public TileManager(int SRID, double tilelength, double dgmlength, Connection con, ArrayList<String> calc_gmlids) {
        this.SRID = SRID;
        this.tilelength = tilelength;
        this.dgmlength = dgmlength;
        this.bboxFullExtent = TileManager.getBBoxFullExtent(con, calc_gmlids);
    }

    /**
     * Get the {@link BBox} of the full extent from the database. This equals the full extent of data present in table
     * surface_geometry.
     *
     * @param con
     * @return null on {@link SQLException}
     */
    public static BBox getBBoxFullExtent(Connection con, ArrayList<String> gmlids) {

        ResultSet rs = null;

        if (gmlids == null || gmlids.size() < 1) {
            // no calc GMLID set

            rs = DBController.getResultSet(con, SQLReader
              .readSQLFile(FilePath.EXTENT_total_area.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
        } else {
            String arr[] = new String[gmlids.size()];
            gmlids.toArray(arr);
            Object args[] = {arr};
            rs = DBController.getResultSetPrepared(con, SQLReader
              .readSQLFile(FilePath.EXTENT_calc_gmlids.getPath(), DBSchemaName.MASTER_SCHEMA_NAME), args);

        }

        try {
            while (rs.next()) {
                PGbox2d pgBBox = (PGbox2d) rs.getObject(1);
                double llX = pgBBox.getLLB().x;
                double llY = pgBBox.getLLB().y;
                double urX = pgBBox.getURT().x;
                double urY = pgBBox.getURT().y;
                return new BBox(new Vec2d(llX, llY),
                  new Vec2d(urX, urY));
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
        return null;
    }

    /**
     * Make tiles depending on the given tilelength, dgmlength.
     */
    public void makeTiles() {

        String workerInfo = new WorkerInfo().workerInfo();
        double tilelength = this.tilelength;
        double startX = bboxFullExtent.getXmin();
        double startY = bboxFullExtent.getYmin();
        double deltaX = bboxFullExtent.getWidthX();
        double deltaY = bboxFullExtent.getWidthY();
        double currentX = 0.0;
        double currentY = 0.0;
        int nDgmTiles = nDgmTiles();

        tiles = new ArrayList<>();
        int i = 1;
        int row = 1;
        do {
            // New row
            int col = 1;
            do {
                // New column

                // Surfacetile
                SurfaceTile surfaceTile = new SurfaceTile(
                  new BBox(new Vec2d(startX, startY),
                    new Vec2d(startX + tilelength, startY + tilelength)));

                // Intersection tile
                IntersectionTile intersectionTile = new IntersectionTile(new BBox(
                  new Vec2d(startX - tilelength, startY - tilelength),
                  new Vec2d(startX + 2 * tilelength, startY + 2 * tilelength)));

                // DgmTile
                DgmTile dgmTile = new DgmTile(new BBox(
                  new Vec2d(startX - tilelength * nDgmTiles, startY - tilelength * nDgmTiles),
                  new Vec2d(startX + (1 + nDgmTiles) * tilelength, startY + (1 + nDgmTiles) * tilelength)));

                // Set SRIDs for BBoxes
                surfaceTile.getBbox().setSRID(this.SRID);
                intersectionTile.getBbox().setSRID(this.SRID);
                dgmTile.getBbox().setSRID(this.SRID);

                // TileContainer
                TileContainer tilecontainer = new TileContainer(i, row, col, surfaceTile, intersectionTile, dgmTile);
                tilecontainer.setRetriesLeft(TileManager.TILE_MAX_RETRIES);
                tilecontainer.setWorkerInfo(workerInfo);
                tiles.add(tilecontainer);

                // prepare next iteration
                startX += tilelength;
                currentX += tilelength;
                i++;
                col++;
            } while (currentX < deltaX);
            startX = bboxFullExtent.getXmin();
            startY += tilelength;
            currentY += tilelength;
            currentX = 0.0;
            row++;
        } while (currentY < deltaY);
    }


    /**
     * Write all Tiles to the database.
     * Make sure the tiles table has been created in advance. Note: start and end time are not written.
     *
     * @param con
     */
    public void writeTilesToDB(Connection con) {
        if (tiles == null)
            return;

        PreparedStatement pst = null;

        try {
            con.setAutoCommit(false);
            pst = con.prepareStatement(ADD_TILEBBOX_tileingbboxes);

            for (TileContainer tileContainer : tiles) {

                Object[] args = {tileContainer.getId(),
                  tileContainer.getI(),
                  tileContainer.getJ(),
                  tileContainer.getSurfaceTile().getBbox().getFootprintPolygon(),
                  tileContainer.getIntersectionTile().getBbox().getFootprintPolygon(),
                  tileContainer.getDgmTile().getBbox().getFootprintPolygon(),
                  tileContainer.getWorkerInfo(),
                  tileContainer.getProcessingStatus().statusCode(),
                  tileContainer.getRetriesLeft(),
                  tileContainer.getStartTime(),
                  OffsetDateTime.now()
                };

                DBController.feedPreparedStatement(con, pst, args);
                pst.executeUpdate();
            }

            con.commit();

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, ADD_TILEBBOX_tileingbboxes);
        } finally {
            try {
                con.setAutoCommit(true);
                if (pst != null)
                    pst.close();

            } catch (SQLException ex) {
                ErrorHandler.handleSQLExeption(ex);
            }
        }
    }

    public String tilingInfo() {
        double lx = bboxFullExtent.getWidthX();
        double ly = bboxFullExtent.getWidthY();

        int nTilesX = (int) Math.ceil(lx / this.tilelength);
        int nTilesY = (int) Math.ceil(ly / this.tilelength);

        StringBuilder stb = new StringBuilder();
        stb.append("BBox full extent: ");
        stb.append(bboxFullExtent.toString());
        stb.append("\nTileLength: ");
        stb.append(this.tilelength);
        stb.append("\nDgmLength: ");
        stb.append(this.dgmlength);
        stb.append("\nTiling area: ");
        stb.append(lx);
        stb.append(" x ");
        stb.append(ly);
        stb.append("\nnTiles: ");
        stb.append(nTilesX);
        stb.append(" x ");
        stb.append(nTilesY);
        stb.append(" = ");
        stb.append(nTilesX * nTilesY);
        return stb.toString();
    }

    public String tilingReport(Connection con) {
        int nTilesTotal = nTiles(con);
        int nTilesEmpty = nEmptyTiles(con);
        int nTilesProcessing = nTilesStatus(con, ProcessingStatus.PROCESSING, ComparisonOperators.EQUAL);
        int nTilesNew = nTilesStatus(con, ProcessingStatus.NEW, ComparisonOperators.EQUAL);
        int nTilesFailed = nTilesStatus(con, ProcessingStatus.FAILED, ComparisonOperators.EQUAL);
        int nTilesDone = nTilesStatus(con, ProcessingStatus.DONE, ComparisonOperators.EQUAL);
        int nTilesRemaining = nNextTiles(con);

        int nTilesNonEmpty = nTilesTotal - nTilesEmpty;
        double completion_percent = nTilesDone / (double) nTilesNonEmpty;

        StringBuilder stb = new StringBuilder();
        stb.append("-- Tiling Report --------------------------------")
          .append("\n  Tiles total:        ").append(nTilesTotal)
          .append("\n  Tiles empty:        ").append(nTilesEmpty)
          .append("\n  Tiles not empty:    ").append(nTilesNonEmpty)
          .append("\n  Tiles untouched:    ").append(nTilesNew)
          .append("\n  Tiles processing:   ").append(nTilesProcessing)
          .append("\n  Tiles failed:       ").append(nTilesFailed)
          .append("\n  Tiles done:         ").append(nTilesDone)
          .append("\n  Tiles remaining:    ").append(nTilesRemaining)
          .append("\n  Complete:           ")
          .append(NumberFormatUtil.roundndigit(
            Double.isNaN(completion_percent) ? 0 : completion_percent * 100, 2)).append(" %")
          .append("\n------------------------------------------------");
        return stb.toString();
    }

    public void readTilesFromDB(Connection con) {
        String sql = "SELECT id, i, j, Box2d(surfacegeom), Box2d(intergeom), Box2d(dgmgeom), "
          + "workerinfo, status, retries_left, start_time, end_time "
          + "FROM " + DBSchemaName.MASTER_SCHEMA_NAME + ".tilingbboxes;";

        tiles = new ArrayList<>();

        try (ResultSet rs = DBController.getResultSet(con, sql)) {
            while (rs.next()) {
                // Read tiles
                TileContainer tc = new TileContainer(
                  rs.getInt(1),
                  rs.getInt(2),
                  rs.getInt(3),
                  new SurfaceTile(new BBox((PGbox2d) rs.getObject(4))),
                  new IntersectionTile(new BBox((PGbox2d) rs.getObject(5))),
                  new DgmTile(new BBox((PGbox2d) rs.getObject(6))),
                  rs.getString(7),
                  ProcessingStatus.fromStatusCode(rs.getInt(8)),
                  rs.getInt(9),
                  rs.getObject(10, OffsetDateTime.class),
                  rs.getObject(11, OffsetDateTime.class)
                );

                // Set SRID of BBoxes
                tc.getSurfaceTile().getBbox().setSRID(this.SRID);
                tc.getIntersectionTile().getBbox().setSRID(this.SRID);
                tc.getDgmTile().getBbox().setSRID(this.SRID);

                tiles.add(tc);
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        }
    }

    /**
     * Returns true, if all Tile have {@link ProcessingStatus} DONE or EMPTY.
     *
     * @param con
     * @return
     */
    public boolean isComplete(Connection con) {
        return nTiles(con) - nTilesStatus(con, ProcessingStatus.DONE, ComparisonOperators.GEQ) == 0;
    }

    public boolean isComplete() {
        Connection con = DBController.getConnection();
        boolean isComplete = isComplete(con);
        DBController.close(con);
        return isComplete;
    }

    /**
     * Get the next Tile for processing (StatusCode < {@link ProcessingStatus} Processing (2)) from the database.
     *
     * @param con {@link Connection}
     * @return A {@link TileContainer} for processing or NULL, if no {@link TileContainer} with status < 2 is left.
     */
    public TileContainer getNextTile(Connection con) {
        String workerInfo = new WorkerInfo().workerInfo();
        String sql = SQLReader.readSQLFile(FilePath.getNextTile, DBSchemaName.MASTER_SCHEMA_NAME);
        TileContainer tc = null;

        try {
            // Remember con autocommit state
            boolean autoCommitBefore = con.getAutoCommit();

            // configure connection
            con.setAutoCommit(false);
            PreparedStatement pstmt = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
            Object[] args = {workerInfo, OffsetDateTime.now()};  // This sets TileContainer startTime on DB
            DBController.feedPreparedStatement(con, pstmt, args);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                tc = new TileContainer(
                  rs.getInt(1),
                  rs.getInt(2),
                  rs.getInt(3),
                  new SurfaceTile(new BBox((PGbox2d) rs.getObject(4))),
                  new IntersectionTile(new BBox((PGbox2d) rs.getObject(5))),
                  new DgmTile(new BBox((PGbox2d) rs.getObject(6))),
                  rs.getString(7),
                  ProcessingStatus.fromStatusCode(rs.getInt(8)),
                  rs.getInt(9),
                  rs.getObject(10, OffsetDateTime.class)
                );

                // Set SRID
                tc.getSurfaceTile().getBbox().setSRID(this.SRID);
                tc.getIntersectionTile().getBbox().setSRID(this.SRID);
                tc.getDgmTile().getBbox().setSRID(this.SRID);
            }

            con.commit();
            rs.close();
            pstmt.close();
            con.setAutoCommit(autoCommitBefore);
            return tc;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * True, if there tiles with {@link ProcessingStatus} < PROCESSING(2) available.
     *
     * @param con
     * @return
     */
    public boolean hasNextTile(Connection con) {
        return nNextTiles(con) > 0;
    }

    public boolean hasNextTile() {
        Connection con = DBController.getConnection();
        boolean hasNext = hasNextTile(con);
        DBController.close(con);
        return hasNext;
    }

    /**
     * Number of tiles with {@link ProcessingStatus} < PROCESSING(2).
     *
     * @param con
     * @return
     */
    public int nNextTiles(Connection con) {
        return nTilesStatus(con, ProcessingStatus.PROCESSING, ComparisonOperators.LESS);
    }

    /**
     * Number of empty Tiles.
     *
     * @param con
     * @return
     */
    public int nEmptyTiles(Connection con) {
        // Empty tiles are not touched, status remains empty at all time ( = code 4)
        return nTilesStatus(con, ProcessingStatus.EMPTY, ComparisonOperators.EQUAL);
    }

    /**
     * Total number of tiles.
     *
     * @param con
     * @return
     */
    public int nTiles(Connection con) {
        String sql = "SELECT count(*) from " + DBSchemaName.MASTER_SCHEMA_NAME + ".tilingbboxes;";
        return DBController.count(con, sql);
    }

    /**
     * Number of tiles based on {@link ComparisonOperators} and {@link ProcessingStatus}. E.g.
     * Number of tiles with {@link ProcessingStatus} < PROCESSING(2).
     *
     * @param con
     * @param status
     * @param operator
     * @return
     */
    private int nTilesStatus(Connection con, ProcessingStatus status, ComparisonOperators operator) {
        String sql = "select count(*) from "
          + DBSchemaName.MASTER_SCHEMA_NAME + ".tilingbboxes t where t.status "
          + operator.symbol() + " "
          + status.statusCode() + ";";
        return DBController.count(con, sql);
    }

    /**
     * Return the number of tiles of length tilelength that is required to cover the dgmlength.
     *
     * @return (int) Math.ceil((this.dgmlength) / this.tilelength)
     */
    private int nDgmTiles() {
        return (int) Math.ceil((this.dgmlength) / this.tilelength);
    }


    public List<TileContainer> getTiles() {
        if (tiles == null || tiles.size() == 0) {
            Connection con = DBController.getConnection();
            readTilesFromDB(con);
            DBController.close(con);
        }
        return tiles;
    }

    public void setTiles(List<TileContainer> tiles) {
        this.tiles = tiles;
    }
}
