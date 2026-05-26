package cluster;

import db.DBController;
import db.TestConnection;
import db.TestConnectionSetup;
import org.ini4j.Ini;
import org.ini4j.IniPreferences;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import util.TestConstants;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.util.prefs.Preferences;

@Ignore("Requires PostgreSQL database")
public class WorkerInfoTest {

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

    @Test
    public void splitJVMNameTest() {
        System.out.println(new WorkerInfo().workerInfo());
        System.out.println(new WorkerInfo().hostname());
        System.out.println(new WorkerInfo().pid());
    }
}
