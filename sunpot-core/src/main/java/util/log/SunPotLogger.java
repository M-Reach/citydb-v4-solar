package util.log;

import cluster.WorkerInfo;
import db.DBSchemaName;
import org.citydb.api.controller.LogController;
import org.citydb.api.log.LogLevel;
import org.citydb.api.registry.ObjectRegistry;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.*;

public class SunPotLogger {

    // private members ----------------------------------------------------------
    private static SunPotLogger instance;
    private final static Logger LOGGER = Logger.getLogger("SunPotLogger");
    private static Handler consoleHandler;
    private static Handler fileHandler;
    private static LogController impExpLogController = null;
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

    // constructor --------------------------------------------------------------
    private SunPotLogger() {
        LOGGER.setUseParentHandlers(false);
        if (ObjectRegistry.getInstance().getLogController() != null) {
            impExpLogController = ObjectRegistry.getInstance().getLogController();
        } else {
            consoleHandler = getDebuggingStreamHandler(System.out, new LogMessageFormatter());
            //consoleHandler = new StreamHandler(System.out, new LogMessageFormatter());
            LOGGER.addHandler(consoleHandler);
//            consoleHandler.setLevel(Level.ALL);
//            LOGGER.setLevel(Level.ALL);
        }
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    public static SunPotLogger getInstance() {
        if (instance == null) {
            instance = new SunPotLogger();
        }
        return SunPotLogger.instance;
    }

    public void log(LogLevel level, String msg) {
        if (impExpLogController != null) {
            impExpLogController.log(level, msg);
        }
        LOGGER.log(translateLogLevel(level), msg);
    }

    public void log(LogLevel level, String msg, Throwable thrown) {
        if (impExpLogController != null) {
            if (thrown != null) {
                impExpLogController.log(level, msg);
                thrown.printStackTrace(System.err);
            } else {
                impExpLogController.log(level, msg);
            }
        }
        LOGGER.log(translateLogLevel(level), msg, thrown);
    }

    public void log(Throwable thrown) {
        log(LogLevel.ERROR, thrown.getMessage(), thrown);
    }

    public void debug(String msg) {
        log(LogLevel.DEBUG, msg);
    }

    public void info(String msg) {
        log(LogLevel.INFO, msg);
    }

    public void warn(String msg) {
        log(LogLevel.WARN, msg);
    }

    public void error(String msg) {
        log(LogLevel.ERROR, msg);
    }

    public void setLevel(LogLevel level) {
        consoleHandler.setLevel(translateLogLevel(level));
        fileHandler.setLevel(translateLogLevel(level));
        LOGGER.setLevel(translateLogLevel(level));
    }

    public void addFileHandler(boolean timeStampLog) {
        WorkerInfo wi = new WorkerInfo();
        String filename = DBSchemaName.getInstance().nodeType() + "_SunpotLog_" + wi.hostname() + "_" + wi.pid();

        if (timeStampLog) {
            Date today = new Date();
            try {
                fileHandler = new FileHandler(
                  dateFormat.format(today) + "_" + filename + ".txt");
            } catch (SecurityException | IOException e) {
                instance.log(LogLevel.ERROR, "InputOutputException", e);
            }
        } else {
            try {
                fileHandler = new FileHandler(filename + ".txt");
            } catch (SecurityException | IOException e) {
                instance.log(LogLevel.ERROR, "InputOutputException", e);
            }
        }
        fileHandler.setFormatter(new LogMessageFormatter());
        LOGGER.addHandler(fileHandler);
    }

    // private methods ----------------------------------------------------------

    /**
     * Translates ImporterExporter {@link LogLevel} to Java logging API {@link Level}
     *
     * @param logLevel
     * @return
     */
    private Level translateLogLevel(LogLevel logLevel) {
        if (logLevel == LogLevel.DEBUG)
            return Level.FINE;

        if (logLevel == LogLevel.WARN)
            return Level.WARNING;

        if (logLevel == LogLevel.INFO) {
            return Level.INFO;
        } else {
            return Level.SEVERE;
        }
    }

    /**
     * Returns a {@link StreamHandler} that flushes after every message for debugging.
     *
     * @param out       {@link OutputStream}
     * @param formatter {@link Formatter}
     * @return
     */
    private StreamHandler getDebuggingStreamHandler(OutputStream out, Formatter formatter) {
        final StreamHandler streamhandler = new StreamHandler(out, formatter) {
            @Override
            public synchronized void publish(final LogRecord record) {
                super.publish(record);
                flush();
            }
        };
        return streamhandler;
    }
}
