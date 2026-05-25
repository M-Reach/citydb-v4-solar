package geometry.pointgrid;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import util.FilePath;

import java.sql.Connection;
import java.util.ArrayList;

public class PointGrid {

    // private members ----------------------------------------------------------
    private int SRID = 0;
    private int gridPointDistance = 100;
    private double gridPointOffset = 0.15;

    private static String MAKE_WALLPOINTS = "SELECT " + DBSchemaName.getInstance().dbSchemaName() + ".wallsurface_pointgrid(?,?,?,?,?);";
    private static String MAKE_ROOFPOINTS = "SELECT " + DBSchemaName.getInstance().dbSchemaName() + ".roofsurface_pointgrid(?,?,?,?,?);";
    private static String MAKE_WALLPOINTS_ALLBLDG = "SELECT " + DBSchemaName.getInstance().dbSchemaName() + ".wallsurface_pointgrid(?,?,?,?);";
    private static String MAKE_ROOFPOINTS_AllBLDG = "SELECT " + DBSchemaName.getInstance().dbSchemaName() + ".roofsurface_pointgrid(?,?,?,?);";

    // constructor --------------------------------------------------------------
    public PointGrid(int sRID, int gridPointDistance, double gridPointOffset) {
        super();
        SRID = sRID;
        this.gridPointDistance = gridPointDistance;
        this.gridPointOffset = gridPointOffset;
    }

    // public methods -----------------------------------------------------------
    public static void setupDB(Connection con) {

        String dbs = DBSchemaName.getInstance().dbSchemaName();

        // setup functions
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_flatroof_direction.getPath(), dbs));
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_normalvector.getPath(), dbs));
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_roof_points.getPath(), dbs));
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_roof_points2.getPath(), dbs));
        DBController.executeUpdate(con, SQLReader.readSQLFile(
          FilePath.SQLFKT_roofsurface_pointgrid_tiling.getPath(), dbs));
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_wall_points.getPath(), dbs));
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_wall_points2.getPath(), dbs));
        DBController.executeUpdate(con, SQLReader.readSQLFile(
          FilePath.SQLFKT_wallsurface_pointgrid_tiling.getPath(), dbs));
    }

    // TODO for some entries in table point_grid_roof there is no geometry, is
    // that ok?
    public void makeWallPoints(Connection con, int tile_id, ArrayList<String> calcGMLIDs) {

        // Specific buildings only
        if (calcGMLIDs != null && calcGMLIDs.size() > 0) {
            String[] b = new String[calcGMLIDs.size()];
            calcGMLIDs.toArray(b);
            Object[] args = {gridPointDistance, gridPointOffset, SRID, tile_id, b};
            DBController.getResultSetPrepared(con, MAKE_WALLPOINTS, args);
        } else {
            // All buildings
            Object[] args = {gridPointDistance, gridPointOffset, SRID, tile_id};
            DBController.getResultSetPrepared(con, MAKE_WALLPOINTS_ALLBLDG, args);
        }

        // create indices
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.CREATE_INDEX_wallpoint.getPath(),
            DBSchemaName.getInstance().dbSchemaName()));

        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.CREATE_INDEX_wallsurface.getPath(),
            DBSchemaName.getInstance().dbSchemaName()));
    }

    // TODO for some entries in table point_grid_roof there is no geometry, is
    // that ok?
    // TODO was soll das ADD Col zeug??
    public void makeRoofPoints(Connection con, int tile_id, ArrayList<String> calcGMLIDs) {

        if (calcGMLIDs != null && calcGMLIDs.size() > 0) {
            String[] b = new String[calcGMLIDs.size()];
            calcGMLIDs.toArray(b);
            Object[] args = {gridPointDistance, gridPointOffset, SRID, tile_id, b};
            DBController.getResultSetPrepared(con, MAKE_ROOFPOINTS, args);
        } else {
            Object[] args = {gridPointDistance, gridPointOffset, SRID, tile_id};
            DBController.getResultSetPrepared(con, MAKE_ROOFPOINTS_AllBLDG, args);
        }

        // create indices
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.CREATE_INDEX_roofpoint.getPath(),
            DBSchemaName.getInstance().dbSchemaName()));

        DBController.execute(con,
          SQLReader.readSQLFile(FilePath.CREATE_INDEX_roofsurface.getPath(),
            DBSchemaName.getInstance().dbSchemaName()));

    }

    // TODO fix this
    /*
     * Don't use this right now. Table is created in make functions.
     */
    // public void createTable( Connection con ) {
    // DBController.executeUpdate( con, SQLReader
    // .readSQLFile( FilePath.CREATE_TABLE_wallpoint.getPath() ) ) );
    //
    // DBController.executeUpdate( con, SQLReader
    // .readSQLFile( FilePath.CREATE_TABLE_roofpoint.getPath() ) ) );
    // }

    public String getSQLCreateTableWallSurface() {
        return "CREATE TABLE " + DBSchemaName.getInstance().dbSchemaName() + ".wallsurface"
          + "(" + "  path integer," + "  geometry geometry,"
          + "  orig_geometry geometry(PolygonZ," + SRID + "),"
          + "  building_id integer," + "  root_id integer,"
          + "  parent_id integer," + "  thematic_id integer,"
          + "  objectclass_id integer," + "  surface_id integer,"
          + "  inclination real," + "  aspect real," + "  area real,"
          + "  midpoint_x double precision," + "  midpoint_y double precision,"
          + "  direction real," + "  exterior_ring geometry" + ");";
    }

    public String getSQLCreateTableWallPoint() {
        return "CREATE TABLE " + DBSchemaName.getInstance().dbSchemaName() + ".wallpoint"
          + "(" + "  surface_id integer," + "  i integer," + "  j integer,"
          + "  imax integer," + "  jmax integer," + "  geom_texture geometry,"
          + "  inclination real," + "  aspect real," + "  geometry geometry,"
          + "  area real," + "  building_id integer,"
          + "  wp_id bigint NOT NULL DEFAULT nextval('"
          + DBSchemaName.getInstance().dbSchemaName() + ".wallpoint_wp_id_seq'::regclass),"
          + "  x double precision," + "  y double precision,"
          + "  z double precision" + ")";
    }

    public String getSQLCreateTableRoofSurface() {
        return "CREATE TABLE " + DBSchemaName.getInstance().dbSchemaName() + ".roofsurface"
          + "(" + "  path integer," + "  geometry geometry,"
          + "  orig_geometry geometry(PolygonZ," + SRID + "),"
          + "  building_id integer," + "  root_id integer,"
          + "  parent_id integer," + "  thematic_id integer,"
          + "  objectclass_id integer," + "  surface_id integer,"
          + "  inclination real," + "  aspect real," + "  area real,"
          + "  flatroof boolean," + "  midpoint_x double precision,"
          + "  midpoint_y double precision," + "  direction real,"
          + "  exterior_ring geometry" + ")";
    }

    public String getSQLCreateTableRoofPoint() {
        return "CREATE TABLE " + DBSchemaName.getInstance().dbSchemaName() + ".roofpoint"
          + "(" + "  surface_id integer," + "  i integer," + "  j integer,"
          + "  imax integer," + "  jmax integer," + "  geom_texture geometry,"
          + "  inclination real," + "  aspect real," + "  geometry geometry,"
          + "  area real," + "  building_id integer,"
          + "  rp_id bigint NOT NULL DEFAULT nextval('"
          + DBSchemaName.getInstance().dbSchemaName() + ".roofpoint_rp_id_seq'::regclass),"
          + "  x double precision," + "  y double precision,"
          + "  z double precision" + ")";
    }

    /**
     * Drops all existing point grid tables (wallpoint, wallsurface, roofpoint,
     * roofsurface).
     *
     * @param con Database connection.
     */
    public void cleanup(Connection con) {

        // Common
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".normalen;");

        // Roofs
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".bbox_roof;");
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".point_grid_roof;");
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".roofpoint;");
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".roofsurface;");

        // Walls
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".bbox_wall;");
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".point_grid_wall;");
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".wallpoint;");
        DBController.executeUpdate(con, "DROP TABLE IF EXISTS "
          + DBSchemaName.getInstance().dbSchemaName() + ".wallsurface;");
    }

    // getter -------------------------------------------------------------------
    public int getSRID() {
        return SRID;
    }

    public int getGridPointDistance() {
        return gridPointDistance;
    }

    public double getGridPointOffset() {
        return gridPointOffset;
    }
}
