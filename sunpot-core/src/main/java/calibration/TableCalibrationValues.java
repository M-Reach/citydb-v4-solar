package calibration;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import util.FilePath;

import java.sql.Connection;

public class TableCalibrationValues {
    public void makeCalibarionValues(Connection con) {
        DBController.executeUpdate(con, SQLReader
          .readSQLFile(FilePath.CREATE_TABLE_calibration_values.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
    }
}
