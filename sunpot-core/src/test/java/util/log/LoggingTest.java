package util.log;

import org.citydb.api.log.LogLevel;
import org.junit.Test;
import util.ErrorHandler;

import java.sql.SQLException;

public class LoggingTest {
    // private members ----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    @Test
    public void sunPotLoggerTest() {

        SunPotLogger spl = SunPotLogger.getInstance();

        spl.log(LogLevel.DEBUG, "debug");
        spl.log(LogLevel.INFO, "info");
        spl.log(LogLevel.WARN, "warn");
        spl.log(LogLevel.ERROR, "error");

        spl.log(LogLevel.ERROR, "ein fehler",
          new NullPointerException("deswegen"));

        ErrorHandler.handleSQLExeption(new SQLException("sqlfehler"),
          "select * \nfrom nix\nwhere a = b;");

        ErrorHandler.handleSQLExeption(new SQLException("DER FEHLER"));

    }
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
