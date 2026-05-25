package tiling;

import cluster.ProcessingStatus;
import cluster.WorkerInfo;
import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import util.ErrorHandler;
import util.FilePath;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;

public class TileContainer {

    private SunPotLogger spl = SunPotLogger.getInstance();

    private int id;
    private int i;
    private int j;
    private SurfaceTile surfaceTile;
    private IntersectionTile intersectionTile;
    private DgmTile dgmTile;
    private ProcessingStatus processingStatus = ProcessingStatus.NEW;
    private int retriesLeft;
    private String workerInfo;

    private OffsetDateTime startTime;
    private OffsetDateTime endTime;

    public TileContainer() {
        startTime = OffsetDateTime.now();
    }

    public TileContainer(int id, int i, int j, SurfaceTile surfaceTile, IntersectionTile intersectionTile, DgmTile dgmTile) {
        this();
        this.id = id;
        this.i = i;
        this.j = j;
        this.surfaceTile = surfaceTile;
        this.intersectionTile = intersectionTile;
        this.dgmTile = dgmTile;
    }

    public TileContainer(int id, SurfaceTile surfaceTile, IntersectionTile intersectionTile, DgmTile dgmTile,
                         String workerInfo, ProcessingStatus processingStatus, int retriesLeft) {
        this();
        this.id = id;
        this.surfaceTile = surfaceTile;
        this.intersectionTile = intersectionTile;
        this.dgmTile = dgmTile;
        this.workerInfo = workerInfo;
        this.processingStatus = processingStatus;
        this.retriesLeft = retriesLeft;
    }

    public TileContainer(int id, int i, int j, SurfaceTile surfaceTile, IntersectionTile intersectionTile, DgmTile dgmTile,
                         String workerInfo, ProcessingStatus processingStatus, int retriesLeft,
                         OffsetDateTime startTime, OffsetDateTime endTime) {
        this.id = id;
        this.i = i;
        this.j = j;
        this.surfaceTile = surfaceTile;
        this.intersectionTile = intersectionTile;
        this.dgmTile = dgmTile;
        this.workerInfo = workerInfo;
        this.processingStatus = processingStatus;
        this.retriesLeft = retriesLeft;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public TileContainer(int id, int i, int j, SurfaceTile surfaceTile, IntersectionTile intersectionTile, DgmTile dgmTile,
                         String workerInfo, ProcessingStatus processingStatus, int retriesLeft,
                         OffsetDateTime startTime) {
        this.id = id;
        this.i = i;
        this.j = j;
        this.surfaceTile = surfaceTile;
        this.intersectionTile = intersectionTile;
        this.dgmTile = dgmTile;
        this.workerInfo = workerInfo;
        this.processingStatus = processingStatus;
        this.retriesLeft = retriesLeft;
        this.startTime = startTime;
    }

    @Override
    public String toString() {
        StringBuilder stb = new StringBuilder();
        stb.append("TileId: ").append(id)
          .append(", i: ").append(i)
          .append(", j: ").append(j)
          .append(", workerInfo: ").append(workerInfo)
          .append(", Status: ").append(processingStatus)
          .append(", retriesLeft: ").append(retriesLeft)
          .append(", startTime: ").append(startTime)
          .append(", endTime: ").append(endTime)
          .append("\nCalcBBox:         ")
          .append(surfaceTile.getBbox().toString())
          .append("\nIntersectionBBox: ")
          .append(intersectionTile.getBbox().toString())
          .append("\nDgmBBox:          ")
          .append(dgmTile.getBbox().toString());
        return stb.toString();
    }

    /**
     * Two {@link TileContainer} instances are equal, if their id, surfaceBBox, intersectionBBox and dgmBBox are equal.
     * WorkerInfo, ProcessingStatus, retries_left and timestamp are ignored in the equals test.
     *
     * @param obj
     * @return
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof TileContainer) {
            TileContainer tc = (TileContainer) obj;
            return this.id == tc.id &&
              this.getSurfaceTile().getBbox().equals(tc.getSurfaceTile().getBbox()) &&
              this.getIntersectionTile().getBbox().equals(tc.getIntersectionTile().getBbox()) &&
              this.getDgmTile().getBbox().equals(tc.getDgmTile().getBbox());
        }
        return false;
    }

    /**
     * Tests if a Tile contains Buildings or BuildingPart (only Buildings listed for calculation).
     * NOTE: This is a quick test using BBoxes only. A building, which is marked as non-empty,
     * may still turn out to be empty when checking with building centroid.
     *
     * @param calcGMLIDs ArrayList<String> of building GMLIDs
     * @param con
     * @return True if empty.
     * @throws SQLException
     */
    public boolean isEmpty(ArrayList<String> calcGMLIDs, Connection con) throws SQLException {
        String sqlIsBldgInTile = SQLReader.readSQLFile(FilePath.isBldgInTile, DBSchemaName.getInstance().dbSchemaName());
        String sqlIsBldgGMLIDinTile = SQLReader.readSQLFile(FilePath.isBldgGMLIDinTile, DBSchemaName.getInstance().dbSchemaName());

        // no calc gmlids listed
        if (calcGMLIDs == null || calcGMLIDs.size() == 0) {
            Object[] args = {surfaceTile.getBbox().getPGbox2d()};
            ResultSet rs = DBController.getResultSetPrepared(con, sqlIsBldgInTile, args);
            if (!rs.next()) {
                processingStatus = ProcessingStatus.EMPTY;
                return true;
            }
        } else {
            // There are calc gmlids listed
            String[] b = new String[calcGMLIDs.size()];
            calcGMLIDs.toArray(b);
            Object[] args = {surfaceTile.getBbox().getPGbox2d(), b};
            ResultSet rs = DBController.getResultSetPrepared(con, sqlIsBldgGMLIDinTile, args);
            if (!rs.next()) {
                processingStatus = ProcessingStatus.EMPTY;
                return true;
            }
        }
        return false;
    }

    /**
     * Set the {@link ProcessingStatus} of a {@link TileContainer} and specify, if the remaining retries should be
     * reduced by one or not.
     *
     * @param con
     * @param status
     * @param decrementRetires
     * @return true, if the update was succesful, false, if something went wrong
     */
    public boolean setProcessingStatus(Connection con, ProcessingStatus status, boolean decrementRetires) {
        this.workerInfo = new WorkerInfo().workerInfo();
        this.processingStatus = status;
        this.endTime = OffsetDateTime.now();

        String sql;
        if (decrementRetires) {
            sql = SQLReader.readSQLFile(FilePath.setTileProcessingStatusReduceRetries, DBSchemaName.MASTER_SCHEMA_NAME);
        } else {
            sql = SQLReader.readSQLFile(FilePath.setTileProcessingStatus, DBSchemaName.MASTER_SCHEMA_NAME);
        }

        try {
            // Remember con autocommit state
            boolean autoCommitBefore = con.getAutoCommit();

            // configure connection
            con.setAutoCommit(false);
            PreparedStatement pstmt = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
            Object[] args = {
              this.workerInfo,
              this.processingStatus.statusCode(),
              this.startTime,
              this.endTime,
              this.id
            };
            DBController.feedPreparedStatement(con, pstmt, args);
            ResultSet rs = pstmt.executeQuery();

            con.commit();
            rs.close();
            pstmt.close();
            con.setAutoCommit(autoCommitBefore);

        } catch (SQLException e) {
            StringBuilder stb = new StringBuilder();
            stb.append("Updating tiling table of following tile failed:\n");
            stb.append(this);
            spl.error(stb.toString());
            ErrorHandler.handleSQLExeption(e, sql);
        }
        return false;
    }

    public IntersectionTile getIntersectionTile() {
        return intersectionTile;
    }

    public SurfaceTile getSurfaceTile() {
        return surfaceTile;
    }

    public void setIntersectionTile(IntersectionTile intersectionTile) {
        this.intersectionTile = intersectionTile;
    }

    public void setSurfaceTile(SurfaceTile surfaceTile) {
        this.surfaceTile = surfaceTile;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public DgmTile getDgmTile() {
        return dgmTile;
    }

    public void setDgmTile(DgmTile dgmTile) {
        this.dgmTile = dgmTile;
    }

    public ProcessingStatus getProcessingStatus() {
        return processingStatus;
    }

    public int getRetriesLeft() {
        return retriesLeft;
    }

    public void setRetriesLeft(int retriesLeft) {
        this.retriesLeft = retriesLeft;
    }

    public String getWorkerInfo() {
        return workerInfo;
    }

    public void setWorkerInfo(String workerInfo) {
        this.workerInfo = workerInfo;
    }

    public OffsetDateTime getStartTime() {
        return startTime;
    }

    public OffsetDateTime getEndTime() {
        return endTime;
    }

    public int getI() {
        return i;
    }

    public void setI(int i) {
        this.i = i;
    }

    public int getJ() {
        return j;
    }

    public void setJ(int j) {
        this.j = j;
    }
}