package db;

import org.citydb.api.log.LogLevel;
import util.ErrorHandler;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseVersion {
    // private members ----------------------------------------------------------
    private String sqlPostGISVersionFull = "SELECT postgis_full_version();";
    private String sqlPostGISSFCGALVersion = "SELECT postgis_sfcgal_version();";
    private String sqlEnableSFCGAL = "set postgis.backend = sfcgal;";
    private String sqlEnableGEOS = "set postgis.backend = geos;";
    private String sqlPostGISMajorVersion = "select substring(postgis_version() from '\\d{1}\\.\\d{1}');";
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    public boolean isPostGISPresent() {
        Connection con = DBController.getConnection();
        ResultSet rs = null;
        boolean ret = false;
        try {
            rs = DBController.getResultSetAndEx(con, sqlPostGISVersionFull);
            ret = rs.next();
        } catch (SQLException e) {
            spl.log(LogLevel.INFO,
              "PostGIS is not installed on the given database;", e);
        } finally {
            DBController.close(rs);
            DBController.close(con);
        }
        return ret;
    }

    /**
     * Check, if SFCGAL is enabled.
     *
     * @return True or false indication success.
     */
    public boolean isSFCGALPresent() {
        Connection con = DBController.getConnection();
        boolean ret = false;
        ResultSet rs = null;
        try {
            rs = DBController.getResultSetAndEx(con,
              sqlPostGISSFCGALVersion);
            ret = rs.next();
        } catch (SQLException e) {
//            ErrorHandler.handleSQLExeption(e, sqlPostGISSFCGALVersion);
            spl.log(LogLevel.INFO,
              "PostGIS SFCGAL is not installed on the given database;", e);
        } finally {
            DBController.close(rs);
            DBController.close(con);
        }
        return ret;
    }

    /**
     * Enable SFCGAL extension.
     *
     * @return True or false indication success.
     */
    public boolean setupSFCGAL() {
        Connection con = DBController.getConnection();
        boolean ret = false;
        String sql = "CREATE EXTENSION postgis_sfcgal;";
        try {
            DBController.executeUpdateEx(con, sql);
            ret = true;
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        } finally {
            DBController.close(con);
        }
        return ret;
    }

    /**
     * Change PostGIS backend for current connection.
     *
     * @param backend Either "geos" or "sfcgal"
     * @return True or false, on successful/failed change.
     */
    public boolean changeBackendTo(String backend) {
        Connection con = DBController.getConnection();
        boolean ret = false;
        if (backend == "sfcgal") {
            try {
                DBController.executeEx(con, sqlEnableSFCGAL);
                spl.info("SFCGAL enabled!");
                ret = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sqlEnableSFCGAL);
            } finally {
                DBController.close(con);
            }
        } else if (backend == "geos") {
            try {
                DBController.executeEx(con, sqlEnableGEOS);
                spl.info("GEOS enabled!");
                ret = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sqlEnableGEOS);
            } finally {
                DBController.close(con);
            }
        } else {
            spl.warn("Warning: Invalid backend specified, nothing happened");
        }
        return ret;
    }

    /**
     * Get SFCGAL version
     *
     * @return
     */
    public String SFCGALVersion() {
        Connection con = DBController.getConnection();
        if (isSFCGALPresent()) {
            ResultSet rs = DBController.getResultSet(con, sqlPostGISSFCGALVersion);
            try {
                rs.next();
                return rs.getString(1);
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sqlPostGISSFCGALVersion);
                return "0.0.0";
            } finally {
                DBController.close(con);
            }
        }
        return "0.0.0";
    }

    /**
     * Return PostGIS major version.
     *
     * @return Returns \"0.0\", if query fails to execute.
     */
    public String postGISMajorVersion() {
        Connection con = DBController.getConnection();
        ResultSet rs = DBController.getResultSet(con, sqlPostGISMajorVersion);
        try {
            rs.next();
            return rs.getString(1);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sqlPostGISMajorVersion);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e, sqlPostGISMajorVersion);
                }
            }
            DBController.close(con);
        }
        return "0.0";
    }

    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
