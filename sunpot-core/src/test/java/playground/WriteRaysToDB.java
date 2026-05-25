
package playground;

import db.DBController;
import db.TestConnection;
import db.TestConnectionSetup;
import org.junit.AfterClass;
import org.junit.BeforeClass;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class WriteRaysToDB {

    // private members ----------------------------------------------------------
    private static Connection con;

    // Setup --------------------------------------------------------------------
    @BeforeClass
    public static void dbSetup() {

        String host = "";
        String dbname = "";
        String username = "";
        String pwd = "";
        int port = 5432;

        TestConnectionSetup.setupTestConnection(
          new TestConnection(host, port, dbname, username, pwd));

        con = DBController.getConnection();
        System.out.println("Initialized DB ressources.");
    }

    @AfterClass
    public static void finalizeDB() {
        DBController.close(con);
        System.out.println("Closed DB ressources.");
    }

    public static void main(String[] args) {
        // TODO Auto-generated method stub

        Statement st = null;

        try {

            con = DBController.getConnection();

            st = con.createStatement();

            for (int i = 1; i <= 211113976; i++) {
                String query = "INSERT INTO performancetest VALUES (" + i + "," + i + 1
                  + "," + i + 2 + "," + i + 3 + ")";
                st.executeUpdate(query);
            }
            System.out.println("done");

        } catch (SQLException ex) {

        } finally {

            try {
                if (st != null) {
                    st.close();
                }

            } catch (SQLException ex) {

            }
        }
    }

}
