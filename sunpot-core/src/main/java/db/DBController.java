package db;

import org.citydb.api.controller.DatabaseController;
import org.citydb.api.database.DatabaseConfigurationException;
import org.citydb.api.database.DatabaseVersionException;
import org.citydb.api.log.LogLevel;
import org.citydb.api.registry.ObjectRegistry;
import org.postgis.Geometry;
import org.postgis.PGbox2d;
import org.postgis.PGbox3d;
import org.postgis.PGgeometry;
import org.postgresql.PGConnection;
import org.postgresql.core.BaseConnection;
import util.Constants;
import util.ErrorHandler;
import util.log.SunPotLogger;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;

public class DBController {

    // Constructor --------------------------------------------------------------
    // Avoid instantiation
    private final static SunPotLogger spl = SunPotLogger.getInstance();

    private DBController() {
    }

    public static void dropSchema(String schemaname, boolean cascade) {
        Connection con = getConnection();
        dropSchema(con, schemaname, cascade);
        close(con);
    }

    /**
     * Drops a database schema.
     *
     * @param con
     * @param schemaname
     * @param cascade
     */
    public static void dropSchema(Connection con, String schemaname, boolean cascade) {
        String sql = "DROP SCHEMA IF EXISTS " + getQualifiedName(schemaname)
          + (cascade ? " CASCADE;" : ";");
        executeUpdate(con, sql);
    }

    /**
     * Drop (CAASCADE !) schema from a database defined by a BASENAME SEPARATOR and an arbitrary postfix.
     *
     * @param con
     * @param schemaBaseName
     * @param separator
     */
    public static void dropSchema(Connection con, String schemaBaseName, String separator) {
        String sql = "SELECT " +
          DBSchemaName.PUBLIC_SCHEMA_NAME + ".dropSchema('" + schemaBaseName + "', '" + separator + "');";
        try {
            Statement stmt = con.createStatement();
            stmt.execute(sql);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        }
    }

    /**
     * Drop (CAASCADE !) schema from a database defined by a BASENAME SEPARATOR and an arbitrary postfix.
     *
     * @param schemaBaseName
     * @param separator
     */
    public static void dropSchema(String schemaBaseName, String separator) {
        Connection con = getConnection();
        dropSchema(con, schemaBaseName, separator);
        DBController.close(con);
    }

    /**
     * Drops a database table.
     *
     * @param tablename
     * @param cascade
     */
    public static void dropTable(String tablename, boolean cascade) {
        Connection con = getConnection();
        dropTable(con, tablename, cascade);
        close(con);
    }

    /**
     * Drops a database table.
     *
     * @param con
     * @param tablename
     * @param cascade
     */
    public static void dropTable(Connection con, String tablename, boolean cascade) {
        String sql = "DROP TABLE IF EXISTS " + getQualifiedName(tablename)
          + (cascade ? " CASCADE;" : ";");
        executeUpdate(con, sql);
    }

    public static void truncateTable(Connection con, String schemaname,
                                     String tablename, boolean cascade) {
        String sql;
        String path = getQualifiedPath(schemaname, tablename);
        if (cascade) {
            sql = "TRUNCATE" + path + "CASCADE;";
        } else {
            sql = "TRUNCATE" + path + ";";
        }
        executePreparedUpdate(con, sql);
    }

    public static void truncateTable(String schemaname, String tablename,
                                     boolean cascade) {
        Connection con = getConnection();
        truncateTable(con, schemaname, tablename, cascade);
        close(con);
    }

    public static void createSchema(String schemaname) {
        Connection con = getConnection();
        createSchema(con, schemaname);
        close(con);
    }

    public static void createSchema(Connection con, String schemaname) {
        if (!schemaExists(con, schemaname)) {
            String sql = "CREATE SCHEMA IF NOT EXISTS \"" + schemaname + "\";";
            executeUpdate(con, sql);
        }
    }

    // public Connection getConnection() {
    // try {
    // Connection con = pool.getConnection();
    // if ( con != null ) {
    // // Setup PostGIS data types
    // ( (PGConnection) con ).addDataType( "geometry",
    // org.postgis.PGgeometry.class );
    // ( (PGConnection) con ).addDataType( "box2d",
    // org.postgis.PGbox2d.class );
    // ( (PGConnection) con ).addDataType( "box3d",
    // org.postgis.PGbox3d.class );
    // return con;
    // }
    // } catch ( SQLException e ) {
    // ErrorHandler.handleSQLExeption( e );
    // System.exit( 1 );
    // }
    // return null;
    // }

    public static Connection getConnection() {
        try {
            DatabaseController dbcontroller = ObjectRegistry.getInstance()
              .getDatabaseController();
            if (dbcontroller.isConnected()) {
                Connection con = dbcontroller.getConnection().unwrap(BaseConnection.class);
                addPgDataTypes(con);
                return con;
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
            return null;
        } catch (NullPointerException e1) {
            // TODO: Remove test connection for final
            TestConnection tc = (TestConnection) ObjectRegistry.getInstance()
              .lookup(Constants.TestConObjName);
            return tc.getConnection();
        }
        return null;
    }

    /**
     * Reconnects the currently set DB profile. Use with caution!!
     */
    public static void reconnect() {
        DatabaseController dbc = ObjectRegistry.getInstance()
          .getDatabaseController();
        try {
            dbc.disconnect();
            dbc.connect(false);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        } catch (DatabaseConfigurationException e) {
            e.printStackTrace();
        } catch (DatabaseVersionException e) {
            e.printStackTrace();
        }
    }

    /**
     * Closes a connection.
     *
     * @param con Connection object to be closed
     * @return <code>true</code> if closing was successful and caused no errors,
     * <code>false</code> if closing cased an exception.
     */
    public static boolean close(Connection con) {
        boolean bol = false;
        if (con != null) {
            try {
                con.close();
                bol = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
            }
        }
        return bol;
    }

    /**
     * Closes a statement. Returns true if the statement was successfully closed.
     *
     * @param stmt <code>Statement</code> object o be closed
     * @return <code>true</code> if closing was successful and caused no errors,
     * <code>false</code> if closing cased an exception.
     */
    public static boolean close(Statement stmt) {
        boolean bol = false;
        if (stmt != null) {
            try {
                stmt.close();
                bol = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
            }
        }
        return bol;
    }

    /**
     * Closes a ResultSet.
     *
     * @param rs <code>ResultSet</code> to be closed
     * @return <code>true</code> if closing was successful and caused no errors,
     * <code>false</code> if closing cased an exception.
     */
    public static boolean close(ResultSet rs) {
        boolean bol = false;
        if (rs != null) {
            try {
                rs.close();
                bol = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
            }
        }
        return bol;
    }

    /**
     * Returns the nextval of a sequence.
     *
     * @param con
     * @param sequence
     * @return
     */
    public static int getNextVal(Connection con, String sequence) {
        int nextval = -1;
        if (con != null && sequence != null) {
            String sql = "SELECT nextval('" + sequence + "');";
            ResultSet rs;
            try {
                rs = getResultSet(con, sql);
                if (rs == null)
                    throw new SQLException(
                      "The sequence you wanted to work on does not exist.");
                rs.next();
                nextval = rs.getInt(1);
                DBController.closeRsStmt(rs);
                return nextval;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sql);
            }
        } else {
            throw new IllegalArgumentException(
              "Either sequence or connection is null.");
        }
        return nextval;
    }

    /**
     * Closes a <code>ResultSet</code> and if possible the <code>Statement</code>
     * it was created from.
     *
     * @param rs ResultSet
     * @return <code>true</code> if closing was successful and caused no errors,
     * <code>false</code> if closing cased an exception.
     */
    public static boolean closeRsStmt(ResultSet rs) {
        boolean bol = false;
        if (rs != null) {
            try {
                Statement st = rs.getStatement();
                rs.close();
                if (st != null)
                    close(st);
                bol = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
            }
        }
        return bol;
    }

    /**
     * Closes a <code>ResultSet</code> and if possible the <code>Statement</code>
     * and <code>Connection</code> it was created from.
     *
     * @param rs ResultSet
     * @return <code>true</code> if closing was successful and caused no errors,
     * <code>false</code> if closing cased an exception.
     */
    public static boolean closeRsStmtCon(ResultSet rs) {
        boolean bol = false;
        if (rs != null) {
            try {
                Statement st = rs.getStatement();
                Connection con = st.getConnection();
                close(rs);
                close(st);
                close(con);
                bol = true;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
            }
        }
        return bol;
    }

    // Public static methods ----------------------------------------------------

    /**
     * Executes the given SQL statement, which may return multiple results. In
     * some (uncommon) situations, a single SQL statement may return multiple
     * result sets and/or update counts. Normally you can ignore this unless you
     * are (1) executing a stored procedure that you know may return multiple
     * results or (2) you are dynamically executing an unknown SQL string. The
     * execute method executes an SQL statement and indicates the form of the
     * first result. You must then use the methods getResultSet or getUpdateCount
     * to retrieve the result, and getMoreResults to move to any subsequent
     * result(s).
     *
     * @param con <code>Connection</code> to use for the operation.
     * @param sql SQL <Code>String</code> to execute.
     * @return <code>true</code> if the first result is a <code>ResultSet</code>
     * object; <code>false</code> if it is an update count or there are no
     * results.
     */
    public static boolean execute(Connection con, String sql) {
        boolean ret = false;
        if (con != null && sql != null) {
            Statement stmt = null;
            try {
                con.setAutoCommit(false);
                stmt = con.createStatement();
                ret = stmt.execute(sql);
                con.commit();
                con.setAutoCommit(true);
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sql);
            } finally {
                if (stmt != null)
                    DBController.close(stmt);
            }
        }
        return ret;
    }

    /**
     * Executes the given SQL statement, which may return multiple results. In
     * some (uncommon) situations, a single SQL statement may return multiple
     * result sets and/or update counts. Normally you can ignore this unless you
     * are (1) executing a stored procedure that you know may return multiple
     * results or (2) you are dynamically executing an unknown SQL string. The
     * execute method executes an SQL statement and indicates the form of the
     * first result. You must then use the methods getResultSet or getUpdateCount
     * to retrieve the result, and getMoreResults to move to any subsequent
     * result(s).
     *
     * @param con <code>Connection</code> to use for the operation.
     * @param sql SQL <Code>String</code> to execute.
     * @return <code>true</code> if the first result is a <code>ResultSet</code>
     * object; <code>false</code> if it is an update count or there are no
     * results.
     * @throws SQLException
     */
    public static boolean executeEx(Connection con, String sql)
      throws SQLException {
        boolean ret = false;
        if (con != null && sql != null) {
            Statement stmt = null;

            con.setAutoCommit(false);
            stmt = con.createStatement();
            ret = stmt.execute(sql);
            con.commit();
            con.setAutoCommit(true);
            if (stmt != null)
                DBController.close(stmt);
        }
        return ret;
    }

    /**
     * Executes a query on con and get the its ResultSet using db fetching. NOTE:
     * Cursor needs to be closed!
     *
     * @param con       Connection object to work on
     * @param query     Query implementing Queries interface
     * @param fetchsize Number of rows to be fetched
     * @return ResultSet or null if con == null or query == null
     */
    public static ResultSet getResultSet(Connection con, String query,
                                         int fetchsize) {
        if (con != null && query != null) {

            try {
                con.setAutoCommit(false);
                Statement st = con.createStatement(ResultSet.TYPE_FORWARD_ONLY,
                  ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT);

                st.setFetchSize(fetchsize);

                ResultSet rs = st.executeQuery(query);
                return rs;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
            }
        }
        return null;
    }

    /**
     * Executes a query on <code>con</code> and get the its <code>ResultSet</code>
     * using db fetching. NOTE: Cursor needs to be closed! The returned
     * <code>ResultSet</code> is scrollable.
     *
     * @param con       Connection object to work on
     * @param query     Query implementing Queries interface
     * @param fetchsize Number of rows to be fetched
     * @return ResultSet or null if con == null or query == null
     */
    public static ResultSet getResultSetScrollable(Connection con, String query,
                                                   int fetchsize) {
        if (con != null && query != null) {

            try {
                con.setAutoCommit(false);
                Statement st = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,
                  ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT);

                st.setFetchSize(fetchsize);

                ResultSet rs = st.executeQuery(query);
                return rs;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
            }
        }
        return null;
    }

    /**
     * Executes a query on con and get the its ResultSet
     *
     * @param con   Connection object to work on
     * @param query Query implementing Queries interface
     * @return ResultSet or <code>null</code> if <code>con == null</code> or
     * <code>query == null</code>
     */
    public static ResultSet getResultSet(Connection con, String query) {
        if (con != null && query != null) {
            try {
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(query);
                return rs;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
            }
        }
        return null;
    }

    /**
     * Executes a query on con and get the its ResultSet using db fetching. NOTE:
     * Cursor needs to be closed!
     *
     * @param con       Connection object to work on
     * @param query     Query implementing Queries interface
     * @param fetchsize Number of rows to be fetched
     * @return ResultSet or <code>null</code> if <code>con == null</code> or
     * <code>query == null</code>
     */
    public static ResultSet getResultSetAndEx(Connection con, String query,
                                              int fetchsize) throws SQLException {
        if (con != null && query != null) {

            con.setAutoCommit(false);

            Statement st = con.createStatement(ResultSet.TYPE_FORWARD_ONLY,
              ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT);

            st.setFetchSize(fetchsize);

            ResultSet rs = st.executeQuery(query);
            return rs;
        }
        return null;
    }

    /**
     * Executes a query on con and get the its ResultSet
     *
     * @param con   Connection object to work on
     * @param query SQL String
     * @return ResultSet or <code>null</code> if <code>con == null</code> or
     * <code>query == null</code>
     */
    public static ResultSet getResultSetAndEx(Connection con, String query)
      throws SQLException {
        if (con != null && query != null) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
            return rs;
        }
        return null;
    }


    /**
     * Vacuum full database.
     */
    public static void vacuum() {
        Connection con = DBController.getConnection();
        vacuum(con);
        DBController.close(con);
    }

    /**
     * Vcuum full database according to {@link Connection}.
     *
     * @param con
     */
    public static void vacuum(Connection con) {
        String sql = "VACUUM VERBOSE ANALYZE;";
        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        }
    }

    /**
     * Vacuum specific table.
     *
     * @param con
     * @param schema
     * @param tablename
     */
    public static void vacuumTable(Connection con, String schema, String tablename) {
        String sql = "VACUUM VERBOSE ANALYZE " + getQualifiedPath(schema, tablename) + ";";
        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        }
    }

    /**
     * Vacuum specific table.
     *
     * @param schema
     * @param tablename
     */
    public static void vacuumTable(String schema, String tablename) {
        Connection con = DBController.getConnection();
        vacuumTable(con, schema, tablename);
        DBController.close(con);
    }

    /**
     * Execute an update query. Makes use of transactions. Statements are closed.
     *
     * @param con   Connection object to work on
     * @param query Query implementing Queries interface
     */
    public static void executeUpdate(Connection con, String query) {
        if (con != null && query != null) {
            Statement st = null;

            try {
                con.setAutoCommit(false);
                st = con.createStatement();
                st.executeUpdate(query);
                con.commit();
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
                if (con != null) {
                    try {
                        con.rollback();
                    } catch (SQLException e1) {
                        ErrorHandler.handleSQLExeption(e1, query);
                    }
                }
            } finally {
                if (st != null)
                    try {
                        st.close();
                    } catch (SQLException e2) {
                        ErrorHandler.handleSQLExeption(e2, query);
                    }
            }
        }
    }

    /**
     * Execute an update query. Makes use of transactions. Statements are closed.
     *
     * @param con   Connection object to work on
     * @param query Query implementing Queries interface
     * @throws SQLException
     */
    public static void executeUpdateEx(Connection con, String query)
      throws SQLException {
        if (con != null && query != null) {
            con.setAutoCommit(false);
            Statement st = con.createStatement();
            st.executeUpdate(query);
            con.commit();
            st.close();
        }
    }

    /**
     * Executes an update query on the given connection object. Uses transactions.
     * <br>
     * <b>WARNING:</b> Only works for String, Integer, Long, Float and Double
     * args. Number and ordering of placeholders (?) in the query must fit args.
     *
     * @param con   Connection object to work on
     * @param query Query implementing Queries interface
     * @param args  Object[] array containing the parameters for the query.
     */
    public static void executePreparedUpdate(Connection con, String query,
                                             Object... args) {
        if (con != null && query != null && args != null) {
            if (getQueryParamCount(query) == args.length) {
                try (PreparedStatement pst = makePreparedStatement(con, query,
                  args)) {
                    con.setAutoCommit(false);
                    pst.executeUpdate();

                    con.commit();

                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e, query);

                    try {
                        if (con != null)
                            con.rollback();
                    } catch (SQLException e1) {
                        ErrorHandler.handleSQLExeption(e1, query);
                    }
                }
            } else {
                SQLException ex = new SQLException(
                  "Wrong number of PreparedStatement obj.");
                try {
                    throw ex;
                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(ex, query);
                }
            }
        }
    }

    /**
     * Executes a query on the given connection object. Uses transactions. <br>
     * <b>WARNING:</b> Only works for String, Integer, Long, Float and Double
     * args. Number and ordering of placeholders (?) in the query must fit args.
     *
     * @param con   Connection object to work on
     * @param query Query implementing Queries interface
     * @param args  Object[] array containing the parameters for the query.
     */
    public static void executePrepared(Connection con, String query,
                                       Object... args) {
        if (con != null && query != null && args != null) {
            if (getQueryParamCount(query) == args.length) {
                try (PreparedStatement pst = makePreparedStatement(con, query,
                  args)) {
                    con.setAutoCommit(false);
                    pst.execute();

                    SQLWarning warn = pst.getWarnings();

                    if (warn != null) {
                        System.out.println(warn.getMessage());
                    }

                    con.commit();

                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e, query);

                    try {
                        if (con != null)
                            con.rollback();
                    } catch (SQLException e1) {
                        ErrorHandler.handleSQLExeption(e1, query);
                    }
                }
            } else {
                SQLException ex = new SQLException(
                  "Wrong number of PreparedStatement obj.");
                try {
                    throw ex;
                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(ex, query);
                }
            }
        }
    }

    /**
     * Executes a prepared update statement not returning a result set.
     *
     * @param con Connection object to work on
     * @param pst PreparedStatement obj to execute
     */
    public static void executePreparedUpdate(Connection con,
                                             PreparedStatement pst) {

        if (con != null && pst != null) {

            try {
                // TODO why not autocommit?
                con.setAutoCommit(false);
                pst.executeUpdate();
                con.commit();

            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);

                try {
                    if (con != null)
                        con.rollback();
                } catch (SQLException e1) {
                    ErrorHandler.handleSQLExeption(e1);
                }
            }
        }
    }

    /**
     * Retrieves a ResultSet using a PreparedStatement
     *
     * @param con   Connection object to work on
     * @param query Query implementing Queries interface
     * @param args  Object[] array containing the parameters for the query.
     * @return ResultSet or <code>null</code> if <code>con == null</code> or
     * <code>query == null</code>
     */
    public static ResultSet getResultSetPrepared(Connection con, String query,
                                                 Object... args) {

        try {
            PreparedStatement pst = makePreparedStatement(con, query, args);
            // spl.info(pst.toString());
            return pst.executeQuery();
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, query);
            return null;
        }
    }

    /**
     * Retrieves a ResultSet using a PreparedStatement<br>
     * <b>Warning:</b> <br>
     * Cursor needs to be closed.
     *
     * @param con       Connection object to work on
     * @param query     Query implementing Queries interface
     * @param fetchsize Number of row to fetch
     * @param args      Object[] array containing the parameters for the query.
     * @return ResultSet or <code>null</code> if <code>con == null</code> or
     * <code>query == null</code>
     */
    public static ResultSet getResultSetPrepared(Connection con, String query,
                                                 int fetchsize, Object... args) {

        try {
            con.setAutoCommit(false);
            PreparedStatement pst = makePreparedStatement(con, query, args);
            pst.setFetchSize(fetchsize);
            return pst.executeQuery();
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, query);
            return null;
        }
    }

    /**
     * Checks if a regclass exists on the DB. Can be used to e.g. check for
     * existance of sequences.
     *
     * @param con       The connection object to work on
     * @param classname name of the regclass e.g. a sequence
     * @return <code>true</code> or <code>false</code>
     */
    public static boolean classExists(Connection con, String classname) {

        if (con != null && classname != null) {
            String sql = "SELECT EXISTS(SELECT relname FROM pg_class WHERE relname = ? );";
            ResultSet rs = null;
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, classname);
                rs = st.executeQuery();
                boolean ret = false;
                if (rs.next())
                    ret = rs.getBoolean(1);
                rs.close();
                return ret;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
                return false;
            }
        }
        return false;
    }

    /**
     * Checks if the specified schema exists on the DB
     *
     * @param con        <code>Connection</code> object to work on
     * @param schemaname name of the DB schema
     * @return <code>true</code> or <code>false</code>
     */
    public static boolean schemaExists(Connection con, String schemaname) {

        if (con != null && schemaname != null) {
            String sql = "SELECT EXISTS(SELECT schema_name FROM information_schema.schemata WHERE schema_name = ?);";
            ResultSet rs = null;
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, schemaname);
                rs = st.executeQuery();
                boolean ret = false;
                if (rs.next())
                    ret = rs.getBoolean(1);
                rs.close();
                return ret;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
                return false;
            }
        }
        return false;
    }

    /**
     * Checks if a table exists in an specified schema on the db
     *
     * @param con        <code>Connection</code> object to work on
     * @param schemaname name of the DB schema; if <code>null</code> = "public"
     * @param tablename  name of table
     * @return <code>true</code> or <code>false</code>
     */
    public static boolean tableExists(Connection con, String schemaname,
                                      String tablename) {

        if (schemaname == null)
            schemaname = "public";
        if (con != null && tablename != null) {
            String sql = "SELECT EXISTS(SELECT * FROM PG_TABLES WHERE "
              + "schemaname= ? AND tablename = ?);";
            ResultSet rs = null;
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, schemaname);
                st.setString(2, tablename);
                rs = st.executeQuery();
                boolean ret = false;
                if (rs.next())
                    ret = rs.getBoolean(1);
                rs.close();
                return ret;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e);
                return false;
            }
        }
        return false;
    }

    /**
     * @param schemaname Name of DB schema
     * @param tablename  Name of table
     * @param colname    Name of column
     * @param srid
     */
    public void updateColSRID(String schemaname, String tablename,
                              String colname, int srid) {
        Connection con = getConnection();
        String sql = "UPDATE" + getQualifiedPath(schemaname, tablename) + "SET "
          + colname + " = ST_SetSRID(" + colname + "," + srid + ");";
        executeUpdate(con, sql);
        close(con);
    }

    /**
     * Query SRID of a 3DCityDB instance.
     *
     * @param con
     * @return The SRID as int. If the query fails or the database is empty, 0 is returned.
     */
    public static int get3DCityDBSrid(Connection con) {

        String sql = "SELECT * FROM citydb.database_srs;";

        try (ResultSet rs = DBController.getResultSet(con, sql)) {
            if (rs.next()) {
                int srid = rs.getInt(1);
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        }
        return 0;
    }

    public static boolean resetSequence(Connection con, String schemaname,
                                        String sequencename) {

        boolean bol = false;
        String path = getQualifiedPath(schemaname, sequencename);
        String sql = "ALTER SEQUENCE" + path + "RESTART WITH 0;";
        // String sql = "ALTER SEQUENCE" + path + "RESTART;";

        if (schemaExists(con, schemaname)) {
            if (classExists(con, sequencename)) {
                executeUpdate(con, sql);
                bol = true;
            }
        }
        return bol;
    }

    public boolean resetSequence(String schemaname, String sequencename) {
        Connection con = getConnection();
        boolean bol = resetSequence(con, schemaname, sequencename);
        close(con);
        return bol;
    }

    /**
     * Sets the parameters for a PreparedStatement
     *
     * @param con   Connection object to work on
     * @param query SQL String
     * @param args  Object[] array containing the parameters for the query.<br>
     *              <b>Warning: </b><br>
     *              Currently only
     *              <code>String, Integer, Double, Long, Float, PGgermetry,
     *              <code>PGbox2d</code> and <code>PGbox3d</code> objects are
     *              supported.
     * @return
     */
    public static PreparedStatement makePreparedStatement(Connection con,
                                                          String query, Object... args) {
        if (con != null && query != null && args != null) {
            if (getQueryParamCount(query) == args.length) {

                try {

                    PreparedStatement pst = con.prepareStatement(query,
                      ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY,
                      ResultSet.HOLD_CURSORS_OVER_COMMIT);

                    int cnt = 0;

                    for (Object obj : args) {
                        cnt++;
                        if (obj instanceof String || obj instanceof Character) {
                            pst.setString(cnt, obj.toString());
                            continue;
                        } else if (obj instanceof Integer) {
                            pst.setInt(cnt, ((Integer) obj).intValue());
                            continue;
                        } else if (obj instanceof Double) {
                            pst.setDouble(cnt, ((Double) obj).doubleValue());
                            continue;
                        } else if (obj instanceof Long) {
                            pst.setLong(cnt, ((Long) obj).longValue());
                            continue;
                        } else if (obj instanceof Float) {
                            pst.setFloat(cnt, ((Float) obj).floatValue());
                            continue;
                        } else if (obj instanceof Boolean) {
                            pst.setBoolean(cnt, ((Boolean) obj).booleanValue());
                        } else if (obj instanceof Geometry) {
                            pst.setObject(cnt, new PGgeometry((Geometry) obj));
                            continue;
                        } else if (obj instanceof PGbox2d) {
                            pst.setObject(cnt, obj);
                            continue;
                        } else if (obj instanceof PGbox3d) {
                            pst.setObject(cnt, obj);
                            continue;
                        } else if (obj instanceof double[] || obj instanceof Double[]) {
                            Array arr = con.createArrayOf("float8", (Object[]) obj);
                            pst.setArray(cnt, arr);
                            continue;
                        } else if (obj instanceof int[] || obj instanceof int[]) {
                            Array arr = con.createArrayOf("bigint", (Object[]) obj);
                            pst.setArray(cnt, arr);
                            continue;
                        } else if (obj instanceof Integer[] || obj instanceof Integer[]) {
                            Array arr = con.createArrayOf("bigint", (Object[]) obj);
                            pst.setArray(cnt, arr);
                            continue;
                        } else if (obj instanceof String[]) {
                            Array arr = con.createArrayOf("varchar", (Object[]) obj);
                            pst.setArray(cnt, arr);
                            continue;

                        }
                    }

                    return pst;

                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e, query);
                }
            }
            try {
                throw new SQLException(
                  "Prepared Statement parameter count does not match!");
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
            }
        }
        return null;
    }

    /**
     * Feed a {@link PreparedStatement} with Parameters stored in an {@link Object} array.
     * for usage in loops.
     *
     * @param con
     * @param pst
     * @param args
     * @return pst, fed with args. null, if pst or args is null.
     */
    public static PreparedStatement feedPreparedStatement(Connection con, PreparedStatement pst, Object... args) {

        if (pst == null || args == null)
            return null;

        try {
            int cnt = 0;
            for (Object obj : args) {
                cnt++;
                if (obj instanceof String || obj instanceof Character) {
                    pst.setString(cnt, obj.toString());
                } else if (obj instanceof Integer) {
                    pst.setInt(cnt, ((Integer) obj).intValue());
                } else if (obj instanceof Double) {
                    pst.setDouble(cnt, ((Double) obj).doubleValue());
                } else if (obj instanceof Long) {
                    pst.setLong(cnt, ((Long) obj).longValue());
                } else if (obj instanceof Float) {
                    pst.setFloat(cnt, ((Float) obj).floatValue());
                } else if (obj instanceof Boolean) {
                    pst.setBoolean(cnt, ((Boolean) obj).booleanValue());
                } else if (obj instanceof Geometry) {
                    pst.setObject(cnt, new PGgeometry((Geometry) obj));
                } else if (obj instanceof PGbox2d) {
                    pst.setObject(cnt, obj);
                } else if (obj instanceof PGbox3d) {
                    pst.setObject(cnt, obj);
                } else if (obj instanceof double[] || obj instanceof Double[]) {
                    Array arr = con.createArrayOf("float8", (Object[]) obj);
                    pst.setArray(cnt, arr);
                } else if (obj instanceof int[] || obj instanceof int[]) {
                    Array arr = con.createArrayOf("bigint", (Object[]) obj);
                    pst.setArray(cnt, arr);
                } else if (obj instanceof Integer[] || obj instanceof Integer[]) {
                    Array arr = con.createArrayOf("bigint", (Object[]) obj);
                    pst.setArray(cnt, arr);
                } else if (obj instanceof String[]) {
                    Array arr = con.createArrayOf("varchar", (Object[]) obj);
                    pst.setArray(cnt, arr);
                } else if (obj instanceof OffsetDateTime) {
                    pst.setObject(cnt, obj);
                } else if (obj instanceof LocalDate) {
                    pst.setObject(cnt, obj);
                } else if (obj instanceof LocalTime) {
                    pst.setObject(cnt, obj);
                } else if (obj instanceof LocalDateTime) {
                    pst.setObject(cnt, obj);
                }
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
        return pst;
    }

    // public static PStmtExecutor getPStmtExecutor( Queries query, Object... args
    // ) {
    // Connection con = getConnection();
    // return new PStmtExecutor( con, makePreparedStatement( con,
    // query.getSql(), args ) );
    // }
    //
    // public static PStmtExecutor getPStmtExecutor( String sql, Object... args )
    // {
    // Connection con = getConnection();
    // return new PStmtExecutor( con, makePreparedStatement( con, sql,
    // args ) );
    // }

    // public static PStmtExecutor getPStmtExecutor( Queries query,
    // Object... args ) {
    // Connection con = getConnection();
    // return new PStmtExecutor(
    // makePreparedStatement( con, query.getSql(), args ) );
    // }
    //
    // public static PStmtExecutor getPStmtExecutor( String sql, Object... args )
    // {
    // Connection con = getConnection();
    // return new PStmtExecutor( makePreparedStatement( con, sql, args ) );
    // }
    //
    // public static StmtExecutor getStmtExecutor( String sql ) {
    // Connection con = getConnection();
    // sql = setLOD( sql, DEFAULTLOD );
    // return new StmtExecutor( con, sql );
    // }
    //
    // public static StmtExecutor getStmtExecutor( Queries query ) {
    // Connection con = getConnection();
    // return new StmtExecutor( con, query.getSql() );
    // }

    public static boolean isClosed(Connection con) {
        boolean isclosed = true;
        try {
            if (!con.isClosed())
                isclosed = false;
        } catch (SQLException e) {
        }
        return isclosed;
    }

    public static boolean isClosed(Statement stmt) {
        boolean isclosed = true;
        try {
            if (!stmt.isClosed())
                isclosed = false;
        } catch (SQLException e) {
        }
        return isclosed;
    }

    public static void cancel(Statement stmt) {
        if (stmt != null && !isClosed(stmt)) {
            try {
                stmt.cancel();
            } catch (SQLException e) {
                // TODO consume error if fits about code
                // // if ( e.getErrorCode() != 0 )
                // // ErrorHandler.handleSQLExeption( e );
                ErrorHandler.handleSQLExeption(e);
            }
        }
    }

    /**
     * @param con
     * @return Returns the name of database to the given connection or null.
     */
    public static String getDatabaseName(Connection con) {
        String dbname = null;
        try {
            dbname = con.getCatalog();
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
        return dbname;
    }

    /**
     * @return Returns the name of the currently connected database or null.
     */
    public String getDatabaseName() {
        Connection con = getConnection();
        String dbname = null;
        try {
            dbname = con.getCatalog();
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
        close(con);
        return dbname;
    }

    /**
     * Writes a ResultSet as CSV file with a given separator.
     *
     * @param rs        ResultSet
     * @param file      File for output
     * @param separator CSV separator
     */
    public static void exportCSV(ResultSet rs, File file, String separator) {

        try {
            BufferedWriter wr = new BufferedWriter(new FileWriter(file));
            int colcount = rs.getMetaData().getColumnCount();

            // write header
            if (rs.next()) {
                for (int col = 1; col <= colcount; col++) {
                    wr.write(rs.getMetaData().getColumnLabel(col)
                      + (col < colcount ? separator : ""));
                }
            }
            wr.newLine();
            // write lines
            while (rs.next()) {
                for (int col = 1; col <= colcount; col++) {
                    wr.write(rs.getString(col) + (col < colcount ? separator : ""));
                }
                wr.newLine();
            }
            wr.close();
            close(rs);

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        } catch (IOException e) {
            spl.log(LogLevel.ERROR, "InputOutputException", e);
        }
    }

    public static String getURL(String host, int port, String dbname) {
        if (host == null || host.isEmpty()) {
            host = "localhost";
        }
        if (dbname == null || dbname.isEmpty()) {
            dbname = "citydb";
        }
        return "jdbc:postgresql://" + host + ":" + port + "/" + dbname;
    }

    /**
     * Counts the rows of a given ResultSet and sets the iterator before first
     * element.
     *
     * @param rs
     * @return
     */
    public static int countRowsResultSet(ResultSet rs) {
        int rowcount = 0;
        try {
            while (rs.next()) {
                rowcount++;
            }
            rs.beforeFirst();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rowcount;
    }

    /**
     * Queries the number of row of the given table on a given schema.
     *
     * @param con    <code>Connection</code> object to use.
     * @param schema Database schema name.
     * @param table  Table name.
     * @return 0 if an error occures or if the tabel is empty.
     */
    public static int countRows(Connection con, String schema, String table) {
        int rowcount = 0;
        if (schema != null && table != null) {
            String sql = "SELECT count(*) from" + getQualifiedPath(schema, table)
              + ";";

            ResultSet rs;
            try {
                rs = getResultSet(con, sql);
                if (rs == null)
                    throw new SQLException(
                      "The table you wanted to work on does not exist.");
                rs.next();
                rowcount = rs.getInt(1);
                DBController.closeRsStmt(rs);
                return rowcount;
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sql);
            }
        } else {
            throw new IllegalArgumentException(
              "Either schema or table name is null.");
        }
        return rowcount;
    }

    /**
     * Gets the result of a sql count query.
     *
     * @param con <code>Connection</code> object to work on.
     * @param sql SQL query that returns a single <code>integer</code>.
     * @return <code>null</code> if an exception occurs.
     */
    public static int count(Connection con, String sql) {
        Integer ret = null;
        ResultSet rs = null;
        try {
            rs = getResultSet(con, sql);
            rs.next();
            ret = rs.getInt(1);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, sql);
        } finally {
            if (rs != null) {
                try {
                    rs.getStatement().close();
                    rs.close();
                } catch (SQLException e) {
                    ErrorHandler.handleSQLExeption(e, sql);
                }
            }
        }
        return ret;
    }

    /**
     * Get a fully qualified database name like "mySchema"."myTable"
     *
     * @param schemaname Name of the database schema.
     * @param objname    Name of the object, e.g. a table name.
     * @return Fully qualified sql name <code>String</code> with leading and
     * trailing space.
     */
    public static String getQualifiedPath(String schemaname, String objname) {
        return " \"" + schemaname + "\".\"" + objname + "\" ";
    }

    // private methods ----------------------------------------------------------
    public static void addPgDataTypes(Connection con) throws SQLException {
        ((PGConnection) con).addDataType("geometry", PGgeometry.class);
        ((PGConnection) con).addDataType("box3d", PGbox3d.class);
        ((PGConnection) con).addDataType("box2d", PGbox2d.class);
    }

    private static int getQueryParamCount(String query) {
        return countCharInString(query, '?');
    }

    private static int countCharInString(String lookin, char lookfor) {
        int cnt = 0;
        for (int i = 0; i < lookin.length() - 1; i++) {
            if (lookin.charAt(i) == lookfor)
                cnt++;
        }
        return cnt;
    }

    /**
     * Get a fully qualified databse column name like "myColumn".
     *
     * @param objectname The name of the column
     * @return fully qualified column name <code>String</code> with no leading or
     * trailing spaces.
     */
    private static String getQualifiedName(String objectname) {
        return "\"" + objectname + "\"";
    }
}
