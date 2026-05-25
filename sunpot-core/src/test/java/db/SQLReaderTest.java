package db;

import org.junit.Assert;
import org.junit.Test;
import util.FilePath;

public class SQLReaderTest {

    // Tests --------------------------------------------------------------------
    @Test
    public void readSQLFileTest() {

        String dbs = DBSchemaName.MASTER_SCHEMA_NAME;

        String str = SQLReader
          .readSQLFile(FilePath.CREATE_TABLE_HEMISPHERE.getPath(), dbs);
        System.out.println(str);

        String sql = "DROP TABLE IF EXISTS " + DBSchemaName.MASTER_SCHEMA_NAME + ".hemisphere CASCADE; " +
          "CREATE TABLE " + DBSchemaName.MASTER_SCHEMA_NAME +
          ".hemisphere ( hemisphere_id serial primary key, x double precision, y double precision, " +
          "z double precision, azimut real, zenit real, area real, weight_diff double precision, " +
          "geom geometry(geometryz), calibration_value double " +
          "precision, count_points int, anteil_diff double precision, calibration_diffrad double precision );";
        Assert.assertEquals(sql, str);

        // Assert.assertTrue("", str.equals(
//        "DROP TABLE IF EXISTS "+ dbs +".hemisphere CASCADE; CREATE TABLE \"+ dbs +\".hemisphere "
//            + "( x double precision, y double precision, z double precision, "
//            + "azimut real, zenit real, area real, weight_diff double precision ); "
//            + "SELECT AddGeometryColumn('" + dbs + "', 'hemisphere', 'geom', 0, 'GEOMETRY', 3, true );"));
//  }

        // @Test
        // public void readSQLFile2Test() {
        // String str = SQLReader
        // .readSQLFile( new File( FilePath.CREATE_TABLE_HEMISPHERE.getPath() ) );
        // System.out.println( str );
        // assertTrue( "", str.equals(
        // "DROP TABLE IF EXISTS hemisphere CASCADE; CREATE TABLE hemisphere "
        // + "( x double precision, y double precision, z double precision, azimut "
        // + "real, zenit real, area real, weight_diff double precision ); SELECT"
        // + " AddGeometryColumn( , , , 0, , 3, true );" ) );
        // }
    }
}
