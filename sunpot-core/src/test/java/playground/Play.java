package playground;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;

import java.sql.Connection;

public class Play {

    public static void main(String[] args) {
        System.out.println(Runtime.getRuntime().availableProcessors());

        Connection con = DBController.getConnection();

        String sql = SQLReader.readSQLFile("sql/genattrib/directRad_year.sql", DBSchemaName.MASTER_SCHEMA_NAME);

        DBController.execute(con, sql);

    }
    // private fields -----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
