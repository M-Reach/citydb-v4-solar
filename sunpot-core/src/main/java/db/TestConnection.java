
package db;

import util.ErrorHandler;
import util.log.SunPotLogger;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class TestConnection {

    private final String computername;
    private final SunPotLogger spl = SunPotLogger.getInstance();

    private String host = "";
    private int port = 5432;
    private String dbname = "";
    private String url;

    private String user = "postgres";
    private String pwd = "";
    private final Properties props = new Properties();

    private boolean doPrint = true;

    // constructor --------------------------------------------------------------
    private TestConnection() {
        computername = System.getenv("computername");
    }

    public TestConnection(String host, int port, String dbname, String user,
                          String pwd) {
        this();
        this.host = host;
        this.port = port;
        this.dbname = dbname;
        this.user = user;
        this.pwd = pwd;
        url = DBController.getURL(host, port, this.dbname);
    }

    public TestConnection(String host, String dbname, String user, String pwd) {
        this();
        this.host = host;
        this.dbname = dbname;
        this.user = user;
        this.pwd = pwd;
        url = DBController.getURL(host, port, this.dbname);
    }

    public TestConnection(String dbname, String pwd) {
        this();
        this.dbname = dbname;
        this.pwd = pwd;
        url = DBController.getURL(host, port, this.dbname);
    }

    public TestConnection(String dbname) {
        this();
        this.dbname = dbname;
        url = DBController.getURL(host, port, this.dbname);
    }

    // public methods -----------------------------------------------------------
    public Connection getConnection() {
        try {
            props.setProperty("user", user);
            props.setProperty("password", pwd);
            // props.setProperty("loggerLevel", "TRACE");
            props.setProperty("tcpKeepAlive", "true");
            props.setProperty("socketTimeout", "0");

            Connection con = DriverManager.getConnection(url, props);
            DBController.addPgDataTypes(con);
            printConInfo();

            return con;
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
            System.exit(1);
            return null;
        }
    }

    // private methods ----------------------------------------------------------
    private void printConInfo() {
        if (doPrint) {

            StringBuilder stb = new StringBuilder();

            stb.append("\n");
            stb.append(
              "-- Connection Info ------------------------------------------------------------\n");
            stb.append("Computername\t\t" + computername + "\n");
            stb.append("Using TestConnection:\t" + url + "\n");
            stb.append("Connection properties:\n");
            props.forEach((k, v) -> {
                  if (k.equals("password")) {
                      try {
                          stb.append("\t").append(k).append(":\t").append(MessageDigest.getInstance("MD5").digest(((String) v).getBytes())).append("\n");
                      } catch (NoSuchAlgorithmException e) {
                          spl.error(e.getMessage());
                      }
                  } else if (k.equals("user")) {
                      stb.append("\t").append(k).append(":\t\t").append(v).append("\n");
                  } else {
                      stb.append("\t").append(k).append(":\t").append(v).append("\n");
                  }
              }
            );

            stb.append("-------------------------------------------------------------------------------\n");

            spl.info(stb.toString());

            doPrint = false;
        }
    }
}
