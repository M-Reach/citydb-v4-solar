package util.log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;


public class LogMessageFormatter extends Formatter {

    // private members ----------------------------------------------------------
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat(
      "yyyy-MM-dd HH:mm:ss z");

    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------

    /*
     * (non-Javadoc)
     * @see java.util.logging.Formatter#format(java.util.logging.LogRecord)
     */
    @Override
    public String format(LogRecord record) {
        Date date = new Date(record.getMillis());

        // msg header
        String msgHeader = "[ " + dateFormat.format(date) + " ] "
          + record.getLevel();

        // msg without exception attached
        if (record.getThrown() == null) {

            // is loglevel LEQ than fine?
            if (record.getLevel().intValue() <= Level.FINE.intValue()) {
                return record.getMessage() + System.lineSeparator();
            } else {
                return msgHeader + getMsgSeparator(msgHeader) + record.getMessage()
                  + System.lineSeparator() + System.lineSeparator();
            }

        } else {
            // msg with exception
            StringBuilder stb = new StringBuilder();

            stb.append(msgHeader + getMsgSeparator(msgHeader) + record.getMessage()
              + System.lineSeparator());
            // StackTrace class name
            stb.append(record.getThrown().getClass().getName());
            stb.append(System.lineSeparator());

            // StackTrace elements
            for (StackTraceElement stackElem : record.getThrown().getStackTrace()) {
                stb.append("  ");
                stb.append(stackElem.toString());
                stb.append(System.lineSeparator());
            }
            stb.append(System.lineSeparator());
            return stb.toString();
        }
    }

    // private methods ----------------------------------------------------------
    private String getMsgSeparator(String msgHeader) {
        StringBuilder stb = new StringBuilder(" ");
        for (int i = 0; i < (79 - msgHeader.length()); i++) {
            stb.append("-");
        }
        stb.append(System.lineSeparator());
        return stb.toString();
    }
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
