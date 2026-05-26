package db;

import org.ini4j.Ini;
import org.ini4j.IniPreferences;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import util.FilePath;
import util.TestConstants;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.prefs.Preferences;

import static org.junit.Assert.assertTrue;

@Ignore("Requires PostgreSQL database")
public class DBControllerTest {

    // private members ----------------------------------------------------------
    private static Connection con;
    private static Preferences prefs;

    // Setup --------------------------------------------------------------------
    @BeforeClass
    public static void dbSetup() {

        // Parse ini
        String filename = TestConstants.TEST_SETTINGS_INI_PATH;
        Ini ini = null;
        try {
            ini = new Ini(new File(filename));

        } catch (IOException e) {
            e.printStackTrace();
        }

        prefs = new IniPreferences(ini);
        Preferences node = prefs.node(TestConstants.TEST_SETTINGS_DB_NODE_NAME);
        String hostname = node.get("hostname", null);
        int port = Integer.valueOf(node.get("port", null));
        String dbname = node.get("dbname", null);
        String username = node.get("username", null);
        String pwd = node.get("password", null);

        System.out.println("Parsed INI: " + username + "@" + hostname + ":" + port + "/" + dbname);

        // get Connection
        TestConnectionSetup.setupTestConnection(
          new TestConnection(hostname, port, dbname, username, pwd));

        con = DBController.getConnection();
        System.out.println("Initialized DB ressources.");
    }

    @AfterClass
    public static void finalizeDB() {
        DBController.close(con);
        System.out.println("Closed DB ressources.");
    }

    // Tests --------------------------------------------------------------------
    @Test
    public void getConnectionTest() {
        Connection con = DBController.getConnection();
        assertTrue("Test db connection", null != con);
        DBController.close(con);
    }

    @Test
    public void readSQLFileTest() {

        // Setup
        ArrayList<String> filePaths = new ArrayList<String>();
        filePaths.add("sql/sunpoint/FUNCTION_sun_positions.sql");
        filePaths.add("sql/hemisphere/FUNCTION_SKY_HALFDOME.sql");

        for (String filePath : filePaths) {
            String str = SQLReader.readSQLFile(filePath, DBSchemaName.MASTER_SCHEMA_NAME);
            Connection con = DBController.getConnection();
            Statement stmt = null;

            // execute statement
            Exception e = null;
            try {
                stmt = con.createStatement();
                stmt.execute(str);
                stmt.close();
                con.close();

            } catch (SQLException ex) {
                e = ex;
                e.printStackTrace();
            }

            assertTrue("Executing SQL script read from file failed!", e == null);

            // release ressources
            DBController.close(stmt);
            DBController.close(con);
        }
    }

    @Test
    public void testCleanupDB() {
        Connection con = DBController.getConnection();
        boolean condition = false;

        try {
            DBController.executeUpdate(con,
              SQLReader.readSQLFile(FilePath.SQLFKT_drop_function.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

            // DBController.executeUpdate( con, SQLReader
            // .readSQLFile( new File( FilePath.CLEANUP_tables.getPath() ) ) );
            //
            // DBController.execute( con, SQLReader
            // .readSQLFile( new File( FilePath.CLEANUP_functions.getPath() ) ) );

            DBController.execute(con,
              SQLReader.readSQLFile(FilePath.CLEANUP_all.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

            DBController.close(con);
            condition = true;
        } catch (Exception e) {
            System.out.println("catched");
            e.printStackTrace();
        }

        Assert.assertTrue("DB Cleanup failed.", condition);
    }

    @Test
    public void countRowsTest() {
        Connection con = DBController.getConnection();
        String tablename = "countrowtest";
        String schemaname = "public";
        String path = DBController.getQualifiedPath(schemaname, tablename);

        DBController.executeUpdate(con, "DROP TABLE IF EXISTS " + path + ";");
        DBController.executeUpdate(con,
          "CREATE TABLE " + path + " (id varchar);");
        DBController.executeUpdate(con,
          "INSERT INTO " + path + " VALUES ('hans'), ('hans');");

        int rowcount = DBController.countRows(con, "public", "countrowtest");

        Assert.assertEquals("count row method failed.", 2, rowcount, 0);

    }

    @Test
    public void stringAraayPrepStmtTest() {

        String[] strArr = new String[2];
        strArr[0] = "relief1";
        strArr[1] = "relief2";

        Object[] args = {strArr};

        String abfrage = "select id from cityobject where gmlid in(select unnest(?))";

        ResultSet rs = DBController.getResultSetPrepared(con, abfrage, args);

        try {
            while (rs.next()) {
                System.out.println(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void dropSchemaTest() {

        DBController.executeUpdate(con, SQLReader.readSQLFile(
          FilePath.SQLFKT_dropSchema, DBSchemaName.MASTER_SCHEMA_NAME));

        String[] schemata = {"sunpot_hans", "sunpot_peter", "sunpot_avx", "sunpot_h123d", "sunpot"};
        Arrays.stream(schemata).forEach(a -> DBController.createSchema(con, a));

        DBController.dropSchema("sunpot", "_");

        Assert.assertFalse(DBController.schemaExists(con, "sunpot_hans"));
        Assert.assertFalse(DBController.schemaExists(con, "sunpot_peter"));
        Assert.assertFalse(DBController.schemaExists(con, "sunpot_avx"));
        Assert.assertFalse(DBController.schemaExists(con, "sunpot_h123d"));

        DBController.dropSchema("sunpot", "");
        Assert.assertFalse(DBController.schemaExists(con, "sunpot"));
    }

}
