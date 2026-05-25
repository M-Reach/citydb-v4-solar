package util;

import org.citydb.api.log.LogLevel;
import util.log.SunPotLogger;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.SQLException;


public class ErrorHandler {

    // private fields -----------------------------------------------------------
    private static SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    private ErrorHandler() {
    }

    public static void handleSQLExeption(SQLException e) {
        spl.log(e);
    }

    public static void handleSQLExeption(SQLException e, String query) {
        spl.log(LogLevel.ERROR,
          "SQL Statement:" + System.lineSeparator() + System.lineSeparator()
            + query + System.lineSeparator() + System.lineSeparator() +
            e.getMessage() + System.lineSeparator() + System.lineSeparator() + e.fillInStackTrace());
    }

    /**
     * Returns the stack trace of a {@link Throwable} as {@link String}
     *
     * @param e
     * @return
     */
    public static String stackTraceAsString(Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
