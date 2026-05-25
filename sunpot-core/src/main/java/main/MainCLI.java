package main;

import cluster.NodeTypes;
import config.SunpotConfig;
import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import db.TestConnection;
import io.out.pointresults.PointResultExporter;
import org.citydb.api.log.LogLevel;
import org.citydb.api.registry.ObjectRegistry;
import org.kohsuke.args4j.*;
import util.Constants;
import util.ErrorHandler;
import util.FilePath;
import util.log.SunPotLogger;

import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;

public class MainCLI {

    private final RuntimeController runTimeController = new RuntimeController();
    private SunpotConfig sunpotConfig;
    private final SunPotLogger spl = SunPotLogger.getInstance();

    // Args4j
    private ParserProperties parserProperties;
    private CmdLineParser parser;
    private final int usageWidth = 120;

    // db connection ----------------------------------------------------------
    @Option(name = "-h", usage = "Hostname or IP address of the PostgreSQL DB server", metaVar = "hostname")
    private String host = "localhost";

    @Option(name = "-p", usage = "Port of the PostgreSQL DB server.", metaVar = "port")
    private int port = 5432;

    @Option(name = "-d", usage = "Database name", metaVar = "dbname")
    private String dbname = "citydb";

    @Option(name = "-u", usage = "Database user name.", metaVar = "username")
    private String username = "postgres";

    @Option(name = "-pw", usage = "Database user password.", metaVar = "password")
    private String password = "postgres";

    // Config file ------------------------------------------------------------
    @Argument(usage = "Sunpot config XML file path.", metaVar = "/path/to/config.xml", index = 0)
    private String sunpotConfigPath;

    // Node type
    @Option(name = "-t", usage = "Type of this node.", metaVar = "nodeType")
    private NodeTypes nodeType = NodeTypes.MASTER;

    // Test run config
    @Option(name = "-tr", usage = "Perform a testrun with n bldg per tile.", metaVar = "testRun")
    private int testrun = 0;

    // Cleanup mode -----------------------------------------------------------
    @Option(name = "-R", usage = "Cleanup mode: Drop master and worker schemata and genAttribs and quit.", forbids = {"-r", "-Rw"})
    private boolean cleanupDBQuit = false;

    @Option(name = "-r", usage = "Drop master and worker schemata and genAttribs and run Sunpot.", forbids = {"-R", "-Rw"})
    private boolean cleanupDB = false;

    @Option(name = "-Rw", usage = "Drops worker schemata only and quit.", forbids = {"-R", "-r"})
    private boolean cleanupWorkerShemataQuit = false;

    // CSV Export -------------------------------------------------------------
    @Option(name = "-o", usage = "CSV output folder path.", metaVar = "/path/to/folder", forbids = {"-r", "-Rw", "-R"})
    private String csvOutputFolderPath;

    @Option(name = "-e", usage = "CSV output option: a=all | m=monthly | y=yearly | f=full table gmlid",
      metaVar = "outputOpt", depends = {"-o"})
    private String csvOutputOption = "f";

    // Version info
    @Option(name = "-v", usage = "Print version info and quit.")
    private boolean versionInfo = false;

    @Option(name = "-help", usage = "Print CLI usage.")
    private boolean getHelp = false;

    // MAIN -------------------------------------------------------------------
    public static void main(String[] args) {
        new MainCLI().doMain(args);
    }

    public void doMain(String[] args) {

        // Configure parser
        parserProperties = ParserProperties.defaults();
        parserProperties.withUsageWidth(usageWidth);
        parser = new CmdLineParser(this, parserProperties);

        // parse CLI args
        try {
            if (args == null || args.length == 0) {
                throw new CmdLineException(parser, "No CLI args specified!", new Exception());
            }
            parser.parseArgument(args);
            printCLIArgs(args);
            this.run();
        } catch (CmdLineException e) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            parser.printUsage(baos);
            StringBuilder stb = new StringBuilder();
            stb.append("Error parsing CLI args: ")
              .append(e.getMessage());
            spl.error(stb.toString());
            logUsage();
            System.exit(1);
        }
    }

    private void run() {
        // Log verion info and quit
        if (versionInfo) {
            logVersionInfo();
            System.exit(0);
        }

        // Log help and quit
        if (getHelp) {
            logUsage();
            System.exit(0);
        }

        // Parse SunpotConfig, not specified, parse DB info and create SunpotConfig
        if (sunpotConfigPath != null) {
            parseSunpotConfig();
        } else {
            // Parse db connection info
            parseDBInfo();
//            spl.error("Sunpot config is required but was not specified!");
        }

        // setup DB connection, which is required for all following options
        setupTestConnection();

        // CSV output and quit
        if (csvOutputFolderPath != null) {
            csvOutput();
            System.exit(0);
        }

        // Cleanup and quit
        if (cleanupDBQuit) {
            cleanupDB();
            System.exit(0);
        }

        if (cleanupWorkerShemataQuit) {
            Connection con = DBController.getConnection();
            cleanupWorkerSchemata(con);
            DBController.close(con);
            System.exit(0);
        }

        // Cleanup
        if (cleanupDB) {
            cleanupDB();
        }

        // Run
        // Set node type
        ObjectRegistry.getInstance().register(Constants.NODE_TYPE, nodeType);
        runSunpot();

        System.exit(0);
    }

    /**
     * Setup the database connection
     */
    private void setupTestConnection() {
        TestConnection tc = new TestConnection(sunpotConfig.getHost(),
          sunpotConfig.getPort(), sunpotConfig.getDbname(),
          sunpotConfig.getUsername(), sunpotConfig.getPassword());
        ObjectRegistry.getInstance().register(Constants.TestConObjName, tc);
    }

    /**
     * Log the sunpot version info.
     *
     * @throws FileNotFoundException
     */
    private void logVersionInfo() {
        String filepath = "version.txt";
        InputStream is = MainCLI.class.getClassLoader().getResourceAsStream(filepath);
        if (is == null) {
            spl.error("Version file not found!");
        }
        spl.info(SQLReader.inputStreamToString(is));
    }

    private void logUsage() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        parser.printUsage(baos);

        StringBuilder stb = new StringBuilder();
        stb.append("CLI usage: \n\n")
          .append("sunpot-core OPTS ARGS\n\n")
          .append(baos.toString())
          .append("\n")
          .append("  Example: sunpot-core" + parser.printExample(OptionHandlerFilter.ALL));
        spl.info(stb.toString());
    }

    private void parseSunpotConfig() {
        File file = new File(sunpotConfigPath);
        if (!file.exists()) {
            spl.error("Config file not found: " + sunpotConfigPath + "" +
              "\nPlease check if path and config file is valid!");
            System.exit(1);
        }

        sunpotConfig = SunpotConfig.unmarshal(file);
        // Overwrite config settings, if set.
        parseDBInfo();

        if (testrun > 0) {
            sunpotConfig.setTestrun(testrun);

            // Remove CalcGMLIDs if set
            sunpotConfig.setCalcGMLIDs(null);
        }
    }

    /**
     * Output ResultsPoints as CSV file
     */
    private void csvOutput() {
        // check, if outputfolder exists
        File outputfolder = new File(csvOutputFolderPath);
        if (!outputfolder.isDirectory()) {
            spl.error("Output folder: " + csvOutputFolderPath + " does not exist!");
            System.exit(1);
        }

        // Get DB Connection
        setupTestConnection();
        Connection con = DBController.getConnection();

        // Setup CSV Exporter
        PointResultExporter pr = new PointResultExporter();

        try {
            switch (csvOutputOption) {
                case "a":
                    pr.exportMonthYear(con, csvOutputFolderPath);
                    break;
                case "m":
                    pr.exportMonthly(con, csvOutputFolderPath);
                    break;
                case "y":
                    pr.exportYear(con, csvOutputFolderPath);
                    break;
                case "f":
                    pr.exportFullTableGMLID(con, csvOutputFolderPath);
                    break;
                default:
                    spl.error("Wrong export type parameter defined!");
                    System.exit(1);
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        } catch (IOException e) {
            spl.log(LogLevel.ERROR, "InputOutputException", e);
        }
    }

    private void parseDBInfo() {
        if (sunpotConfig == null)
            sunpotConfig = new SunpotConfig();

        // host
        if (host != "localhost")
            sunpotConfig.setHost(host);

        if (sunpotConfig.getHost() == null)
            sunpotConfig.setHost(host);

        // port
        if (port != 5432)
            sunpotConfig.setPort(port);

        if (sunpotConfig.getPort() == 0) {
            sunpotConfig.setPort(port);
        }

        // dbname
        if (dbname != "citydb")
            sunpotConfig.setDbname(dbname);

        if (sunpotConfig.getDbname() == null)
            sunpotConfig.setDbname(dbname);

        // username
        if (username != "postgres")
            sunpotConfig.setUsername(username);

        if (sunpotConfig.getUsername() == null)
            sunpotConfig.setUsername(username);

        // password
        if (password != "postgres")
            sunpotConfig.setPassword(password);

        if (sunpotConfig.getPassword() == null)
            sunpotConfig.setPassword(password);
    }

    private void printCLIArgs(String[] args) {
        // print args
        StringBuilder stb = new StringBuilder();
        stb.append("- CLI args --------------------------------------------------------------------\n");
        for (int i = 0; i < args.length; i++) {
            stb.append(args[i] + "\n");
        }
        spl.info(stb.toString());
    }

    /**
     * Cleanup schemata and generic Attributes
     */
    private void cleanupDB() {
        Connection con = DBController.getConnection();
        spl.info("Cleanup DB...");

        // Drop worker schemata
        cleanupWorkerSchemata(con);

        // Drop sunpot master schema
        spl.info("Dropping master schema...");
        DBController.dropSchema(con, DBSchemaName.MASTER_SCHEMA_NAME, true);
        spl.info("Dropping master schema...done!");

        // Drop generic attributes
        spl.info("Cleaning generic attributes...");
        DBController.executeUpdate(con, SQLReader.readSQLFile(FilePath.CLEANUP_GENATTRIB, DBSchemaName.MASTER_SCHEMA_NAME));
        spl.info("Cleaning generic attributes...done!");

        DBController.close(con);
        spl.info("Cleanup DB...done!");
    }

    private void cleanupWorkerSchemata(Connection con) {
        // Drop sunpot worker schemata
        spl.info("Dropping worker schemata...");
        DBController.executeUpdate(con, SQLReader.readSQLFile(
          FilePath.SQLFKT_dropSchema, DBSchemaName.PUBLIC_SCHEMA_NAME));

        DBController.dropSchema(con, DBSchemaName.MASTER_SCHEMA_NAME,
          String.valueOf(DBSchemaName.WORKER_SCHEMA_SUFFIX_SEPARATOR));
        String sql = "DROP FUNCTION IF EXISTS " + DBSchemaName.PUBLIC_SCHEMA_NAME + ".dropSchema;";
        DBController.executeUpdate(con, sql);
        spl.info("Dropping worker schemata...done!");
    }

    /**
     * Run Sunpot
     */
    private void runSunpot() {
        logVersionInfo();
        runTimeController.setSunpotConfig(sunpotConfig);
        runTimeController.run();
    }
}
