package geometry.surface;

import cluster.WorkerInfo;
import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import geometry.point.SurfacePoint;
import util.Constants;
import util.ErrorHandler;
import util.FilePath;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Surfaces implements Constants {
    // private fields -----------------------------------------------------------
    private List<Surface> surfaces;
    private final String GET_WALLSURFACES_TILE;
    private final String GET_ROOFSURFACES_TILE;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    public Surfaces() {
        GET_WALLSURFACES_TILE = SQLReader
          .readSQLFile(FilePath.GET_LOD2_SURFACES_WALL_TILE, DBSchemaName.getInstance().dbSchemaName());
        GET_ROOFSURFACES_TILE = SQLReader
          .readSQLFile(FilePath.GET_LOD2_SURFACES_ROOF_TILE, DBSchemaName.getInstance().dbSchemaName());
    }

    // public methods -----------------------------------------------------------
    public void readSurfaces(Connection con, boolean readWalls, boolean readRoofs) throws Error {
        // lazy init surfaces
        if (surfaces == null)
            surfaces = new ArrayList<>();

        if (readWalls) {
            ResultSet wallSurfacesResultSet = null;
            wallSurfacesResultSet = DBController.getResultSetScrollable(con, GET_WALLSURFACES_TILE, DB_FETCHSIZE);
            readWallSurfaces(con, wallSurfacesResultSet);
        }
        if (readRoofs) {
            ResultSet roofSurfacesResultSet = null;
            roofSurfacesResultSet = DBController.getResultSetScrollable(con, GET_ROOFSURFACES_TILE, DB_FETCHSIZE);
            readRoofSurfaces(con, roofSurfacesResultSet);
        }
    }

    // private methods ----------------------------------------------------------
    private void readWallSurfaces(Connection con, ResultSet rs) throws Error {

        int rssize = DBController.countRowsResultSet(rs);

        int wallPointId;
        int surfaceId = 0; // surface_geometry id
        int thematicId = 0; // thematic surface id
        int buildingRootId; // building root id
        Surface surface = null;
        SurfacePoint pt;

        try {

            while (surface != null && surface.getId() != surfaceId || rs.next()) {

                // store surfaceId, thematicId, buildingRootId
                wallPointId = rs.getInt(1);
                surfaceId = rs.getInt(6);
                thematicId = rs.getInt(7);
                buildingRootId = rs.getInt(8);

                // create Surface
                surface = new Surface(surfaceId, thematicId, buildingRootId,
                  SurfaceType.WallSurface, rs.getDouble(9), rs.getDouble(10),
                  rs.getDouble(11));

                surface.setTextureCoordinatesWKT(rs.getString(16));

                do {
                    // read points
                    pt = new SurfacePoint(wallPointId, rs.getInt(12), rs.getInt(13),
                      rs.getDouble(2), rs.getDouble(3), rs.getDouble(4),
                      rs.getDouble(5), rs.getInt(14), rs.getInt(15));
                    surface.getPoints().add(pt);

                    // move cursor forward
                    if (rs.getRow() == rssize)
                        break;
                    rs.next();
                    wallPointId = rs.getInt(1);
                    surfaceId = rs.getInt(6);
                    thematicId = rs.getInt(7);
                    buildingRootId = rs.getInt(8);

                } while (surface.getId() == surfaceId);

                // add surface to surfaces
                this.surfaces.add(surface);
            }

            DBController.closeRsStmt(rs);

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, GET_WALLSURFACES_TILE);
        }
    }

    private void readRoofSurfaces(Connection con, ResultSet rs) throws Error {

        int rssize = DBController.countRowsResultSet(rs);

        int roofPointId;     // roof point id
        int surfaceId = 0; // surface geometry id
        int thematicId = 0; // thematic surface id
        int buildingRootId = 0; // building root id
        Surface surface = null;
        SurfacePoint pt;

        try {

            while (surface != null && surface.getId() != surfaceId || rs.next()) {

                // store surfaceId, thematicId, buildingRootId
                roofPointId = rs.getInt(1);
                surfaceId = rs.getInt(6);
                thematicId = rs.getInt(7);
                buildingRootId = rs.getInt(8);

                // create Surface
                surface = new Surface(surfaceId, thematicId, buildingRootId,
                  SurfaceType.RoofSurface, rs.getDouble(9), rs.getDouble(10),
                  rs.getDouble(11));

                surface.setTextureCoordinatesWKT(rs.getString(16));

                do {
                    // read points
                    pt = new SurfacePoint(roofPointId, rs.getInt(12), rs.getInt(13),
                      rs.getDouble(2), rs.getDouble(3), rs.getDouble(4),
                      rs.getDouble(5), rs.getInt(14), rs.getInt(15));

                    surface.getPoints().add(pt);

                    // move cursor forward
                    if (rs.getRow() == rssize)
                        break;
                    rs.next();
                    roofPointId = rs.getInt(1);
                    surfaceId = rs.getInt(6);
                    thematicId = rs.getInt(7);
                    buildingRootId = rs.getInt(8);

                } while (surface.getId() == surfaceId);

                // add surface to surfaces
                this.surfaces.add(surface);
            }

            DBController.closeRsStmt(rs);

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, GET_ROOFSURFACES_TILE);
        }
    }

    public void writeSurfacesToDB(Connection con) {
        String sql = "INSERT INTO " + DBSchemaName.MASTER_SCHEMA_NAME + ".surfaces VALUES(?,?,?,?,?,?);";

        try {
            boolean rememberAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            PreparedStatement pstmt = con.prepareStatement(sql);
            for (Surface s : surfaces) {
                pstmt.setInt(1, s.getId());
                pstmt.setInt(2, s.getThematicId());
                pstmt.setInt(3, s.getBuildingRootId());
                pstmt.setString(4, s.getSurfaceType().toString());
                pstmt.setInt(5, s.getPoints().size());
                pstmt.setString(6, new WorkerInfo().workerInfo());
                pstmt.executeUpdate();
            }

            con.commit();
            pstmt.close();
            con.setAutoCommit(rememberAutoCommit);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        }
    }

    public static void createTableSurfaces(Connection con) {
        String sql = SQLReader.readSQLFile(FilePath.CREATE_TABLE_surfaces, DBSchemaName.MASTER_SCHEMA_NAME);
        DBController.executeUpdate(con, sql);
    }

    public static void createIndexSurfaces(Connection con) {
        String sql = SQLReader.readSQLFile(FilePath.CREATE_INDEX_surfaces, DBSchemaName.MASTER_SCHEMA_NAME);
        DBController.executeUpdate(con, sql);
    }

    // getter -------------------------------------------------------------------
    public List<Surface> getSurfaces() {
        return surfaces;
    }
}
