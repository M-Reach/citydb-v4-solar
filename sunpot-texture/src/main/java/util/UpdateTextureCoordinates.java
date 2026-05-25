package util;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import db.TestConnection;
import org.citydb.api.registry.ObjectRegistry;
import org.kohsuke.args4j.*;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpdateTextureCoordinates {

    // private fields -----------------------------------------------------------
    private SunPotLogger spl = SunPotLogger.getInstance();
    private Connection con = null;
    private static String UPDATE_TEXTURE_COORDINATES = "select " + DBSchemaName.MASTER_SCHEMA_NAME + ".update_texture_coordinates(?,?,?);";

    // db connection
    @Option(name = "-h", usage = "Hostname or IP address of the PostgreSQL DB server", required = true, metaVar = "hostname")
    private String host;

    @Option(name = "-p", usage = "Port of the PostgreSQL DB server.")
    private int port = 5432;

    @Option(name = "-d", usage = "Database name", required = true, metaVar = "database name")
    private String dbname;

    @Option(name = "-s", usage = "SRID")
    private int srid = 31468;

    @Option(name = "-u", usage = "Database user name.", metaVar = "username")
    private String username = "postgres";

    @Option(name = "-pw", usage = "Database user password.", metaVar = "password")
    private String password = "postgres";

    @Option(name = "-g", usage = "Grid constant of initial sunpot calculation. (most likely: 200)")
    private int grid = 200;

    @Option(name = "-o", usage = "Offset of initial sunpot calculation. (most likely: 0.15)")
    private double offset = 0.15;

    // monthy or yearly textures
    @Option(name = "-ls", usage = "List all appearance themes.")
    private boolean isListAppearanceThemes = false;

    // settings
    private int usageWidth = 80;

    // public methods -----------------------------------------------------------
    // main method --------------------------------------------------------------
    public static void main(String[] args) {
        new UpdateTextureCoordinates().doMain(args);
    }

    public void doMain(String[] args) {

        // init cmd line parser and parser options
        ParserProperties parserProperties = ParserProperties.defaults();
        parserProperties.withUsageWidth(usageWidth);
        CmdLineParser parser = new CmdLineParser(this, parserProperties);

        try {
            // parse and check args
            parser.parseArgument(args);
            checkOptions(parser);

            setupTestConnection();

            spl.info("Settings for texture coordinate update:\n" + this.toString());

            if (isListAppearanceThemes) {
                ResultSet rs = DBController.getResultSetAndEx(con,
                  SQLReader.readSQLFile(FilePath.GET_APPEARANCE_THEMES, DBSchemaName.MASTER_SCHEMA_NAME));
                while (rs.next()) {
                    spl.info(rs.getString(0));
                }

                DBController.close(rs);
            }

            spl.info("Start Setting up new SQl functions");

            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_texture_coordinates, DBSchemaName.MASTER_SCHEMA_NAME));
            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_update_texture_coordinates, DBSchemaName.MASTER_SCHEMA_NAME));
            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_roof_points, DBSchemaName.MASTER_SCHEMA_NAME));
            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_roof_points2, DBSchemaName.MASTER_SCHEMA_NAME));
            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_wall_points, DBSchemaName.MASTER_SCHEMA_NAME));
            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_wall_points2, DBSchemaName.MASTER_SCHEMA_NAME));

            spl.info("start: new pointgrid roof");

            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_UPDATE_poingrid_roof, DBSchemaName.MASTER_SCHEMA_NAME));

            spl.info("finished: new pointgrid roof");
            spl.info("start: new pointgrid wall");

            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_UPDATE_poingrid_wall, DBSchemaName.MASTER_SCHEMA_NAME));

            spl.info("finished: new pointgrid wall");
            spl.info("start: update texture coodinates based on new pointgrid");


            Object[] args3 = {grid, offset, srid};
            DBController.getResultSetPrepared(con, UPDATE_TEXTURE_COORDINATES, args3);

            spl.info("JOB Finished. Update was successful");


        } catch (CmdLineException e) {
            handleException(parser, e);
            return;
        } catch (Exception e) {
            handleException(parser, e);
            return;
        } finally {
            spl.info("Update Completed");
            closeConnection();
        }
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format(
          "\n host=%s\n port=%s\n dbname=%s\n srid=%s\n username=%s\n password=%s\n grid constant=%s\n offset=%s\n",
          host, port, dbname, srid, username, password, grid, offset);
    }

    private void setupTestConnection() throws SQLException {
        TestConnection tc = new TestConnection(host, port, dbname, username,
          password);
        ObjectRegistry.getInstance().register(Constants.TestConObjName, tc);

        // create DB connection
        if (con == null) {
            con = DBController.getConnection();
            if (con.isClosed())
                throw new SQLException("DB connection is closed!");
            spl.info("DB connection establsihed!");
        }
    }

    @SuppressWarnings("deprecation")
    private void checkOptions(CmdLineParser parser) throws CmdLineException {

        // Check if required options are set
        if (host == null || dbname == null)
            throw new CmdLineException(parser,
              "No host (-h) or db name (-d) given!");
    }

    private void handleException(CmdLineParser parser, Exception e) {
        // if there's a problem in the command line,
        // you'll get this exception. this will report
        // an error message.
        System.err.println();
        System.err.println(e.getMessage());
        System.err.println("\njava UpdateTextureCoordinates [options...] arguments...");
        // print the list of available options
        parser.printUsage(System.err);
        System.err.println();

        // print option sample. This is useful some time
        System.err.println(
          "  Example: java " + parser.printExample(OptionHandlerFilter.ALL));
        System.exit(1);
    }

    private void closeConnection() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                spl.info("DB Connection closed!");
            }
        } catch (SQLException e) {
        }
    }
}
