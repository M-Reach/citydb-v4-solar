package texture;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import db.TestConnection;
import org.citydb.api.registry.ObjectRegistry;
import org.kohsuke.args4j.*;
import texture.classification.context.DefaultClassificationContext;
import texture.classification.strategies.HSVColorRamp240;
import texture.extrapolation.strategies.DefaultExtrapolation;
import texture.interpolation.context.BilinearInterpolationContext;
import texture.interpolation.strategies.BilinearInterpolation;
import util.Constants;
import util.ErrorHandler;
import util.FilePath;
import util.log.SunPotLogger;

import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TextureCLI {

    // private fields -----------------------------------------------------------
    private final SunPotLogger spl = SunPotLogger.getInstance();
    private Connection con = null;
    ParserProperties parserProperties;
    CmdLineParser parser;
    DefaultExtrapolation defaultExtrapolation;
    BilinearInterpolation bi;

    // db connection
    @Option(name = "-h", usage = "Hostname or IP address of the PostgreSQL DB server", metaVar = "hostname")
    private String host;

    @Option(name = "-p", usage = "Port of the PostgreSQL DB server.")
    private int port = 5432;

    @Option(name = "-d", usage = "Database name", metaVar = "database name")
    private String dbname;

    @Option(name = "-u", usage = "Database user name.", metaVar = "username")
    private String username = "postgres";

    @Option(name = "-pw", usage = "Database user password.", metaVar = "password")
    private String password = "a";

    // monthy or yearly textures
    @Option(name = "-y", usage = "Create yearly textures.")
    private boolean isYearlyTextures = false;

    @Option(name = "-m", usage = "Create monthly textures.")
    private boolean isMonthlyTextures = false;

    @Option(name = "-t", usage = "Truncate ALL existing appearances up front.")
    private boolean isTruncateMode = false;

    @Option(name = "-lb", usage = "Lower boundary of value range as integer. If not specified, the lower bound is queried from the DB automatically.")
    private Integer lowerBoundary = null;

    @Option(name = "-ub", usage = "Upper boundary of value range as integer. If not specified, the upper bound is queried from the DB automatically.")
    private Integer upperBoundary = null;

    @Option(name = "-help", usage = "Print CLI usage.")
    private boolean getHelp = false;

    @Argument(usage = "Only required if -m option is used. List of months given as integer [1-12].", metaVar = "args")
    private List<String> arguments = new ArrayList<>();

    // options
    // @Option(name = "-e", usage = "Specify export type")
    // private String exportType;

    // settings
    private final int usageWidth = 80;

    // public methods -----------------------------------------------------------
    // main method --------------------------------------------------------------
    public static void main(String[] args) {
        new TextureCLI().doMain(args);
    }

    public void doMain(String[] args) {

        // init cmd line parser and parser options
        parserProperties = ParserProperties.defaults();
        parserProperties.withUsageWidth(usageWidth);
        parser = new CmdLineParser(this, parserProperties);

        // parse CLI args
        try {
            if (args == null || args.length == 0) {
                throw new CmdLineException(parser, "No CLI args specified!", new Exception());
            }
            printCLIArgs(args);
            parser.parseArgument(args);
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
        try {
            // getHelp
            if (getHelp) {
                logUsage();
                System.exit(0);
            }

            // parse and check args
            checkOptions(parser);


            // truncate option set
            if (isTruncateMode)
                truncateAppearances();

            // // configure texture creation
            // -------------------------------------------
            // // Interpolation
            // BilinearInterpolationContext bicontext = new
            // BilinearInterpolationContext();
            // bicontext.setIterations( 4 );
            // bi = new BilinearInterpolation();
            // bi.setInterpolationContext( bicontext );
            //
            // // Extrapolation
            // defaultExtrapolation = new DefaultExtrapolation();
            initializeStrategies();

            // monthly textures -----------------------------------------------------
            if (isMonthlyTextures)
                generateTexturesMonthly();

            // yearly textures ------------------------------------------------------
            if (isYearlyTextures)
                generateTexturesYearly();

        } catch (CmdLineException e) {
            handleException(parser, e);
            return;
        } catch (SQLException e) {
            handleException(parser, e);
            return;
        } catch (Exception e) {
            handleException(parser, e);
            return;
        } finally {
            closeConnection();
        }
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format(
          "\n host=%s\n port=%s\n dbname=%s\n username=%s\n password=%s"
            + "\n isYearlyTextures=%s\n isMonthlyTextures=%s\n lowerBoundary=%s"
            + "\n upperBoundary=%s\n arguments=%s\n",
          host, port, dbname, username, password, isYearlyTextures,
          isMonthlyTextures, lowerBoundary, upperBoundary, arguments);
    }

    // private methods ----------------------------------------------------------
    private void setupTestConnection() throws SQLException {
        TestConnection tc = new TestConnection(host, port, dbname, username,
          password);
        ObjectRegistry.getInstance().register(Constants.TestConObjName, tc);

        // create DB connection
        if (con == null) {
            con = DBController.getConnection();
            if (con.isClosed())
                throw new SQLException("DB connection is closed!");
            spl.info("DB connection established!");
        }
    }

    @SuppressWarnings("deprecation")
    private void checkOptions(CmdLineParser parser) throws CmdLineException {

        // Check if required options are set
        if (host == null || dbname == null)
            throw new CmdLineException(parser,
              "No host (-h) or db name (-d) given!");

        // are enough args given?
        if (isMonthlyTextures != false && arguments.isEmpty())
            throw new CmdLineException(parser, "No argument given");
    }

    @SuppressWarnings("deprecation")
    private void checkArgs(CmdLineParser parser) throws CmdLineException {
        try {
            for (String arg : arguments) {
                int a = Integer.parseInt(arg);
                if (a < 0 || a > 12) {
                    throw new CmdLineException(parser,
                      "Invalid argument! Only in [1-12] allowed!");
                }
            }
        } catch (NumberFormatException e) {
            throw new CmdLineException(parser,
              "Invalid argument! Only in [1-12] allowed!");
        }
    }

    private void handleException(CmdLineParser parser, Exception e) {
        // if there's a problem in the command line,
        // you'll get this exception. this will report
        // an error message.
        System.err.println();
        System.err.println(e.getMessage());
        System.err.println("\nsunpot-texture [options...] arguments...\n");
        // print the list of available options
        parser.printUsage(System.err);
        System.err.println();

        // print option sample. This is useful some time
        System.err.println(
          "  Example: sunpot-texture " + parser.printExample(OptionHandlerFilter.ALL));
        System.exit(1);
    }

    private void closeConnection() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                spl.info("DB Connection closed!");
            }
        } catch (SQLException e) {
        }
    }

    private void truncateAppearances() throws SQLException {
        setupTestConnection();
        spl.info("Deleting all existing appearances from DB...");
        String query = SQLReader.readSQLFile(FilePath.TRUNCATE_APPEARANCE, DBSchemaName.CITYDB_SCHEMA_NAME);
        DBController.executeEx(con, query);
        spl.info("Deleting all existing appearances from DB...done!");
    }

    public void generateTexturesMonthly() {
        this.isMonthlyTextures = true;

        // check args
        try {
            checkArgs(parser);
        } catch (CmdLineException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // establish DB connection
        try {
            setupTestConnection();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // get bounds from DB
        if (lowerBoundary == null || upperBoundary == null) {
            ResultSet rs = null;
            String query = SQLReader.readSQLFile(FilePath.GET_BOUNDS_GLOBALRAD_MONTH,
              DBSchemaName.MASTER_SCHEMA_NAME);
            try {
                rs = DBController.getResultSetAndEx(con, query);

                rs.next();
                if (lowerBoundary == null)
                    lowerBoundary = rs.getInt(1);

                if (upperBoundary == null)
                    upperBoundary = rs.getInt(2);

            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
            }
            DBController.close(rs);
        }

        spl.info("Settings for monthly texture generation:\n" + this.toString());

        // Classification context
        DefaultClassificationContext rampcontext = new DefaultClassificationContext();
        rampcontext.setLowerBound(lowerBoundary);
        rampcontext.setUpperBound(upperBoundary);
        HSVColorRamp240 colorramp = new HSVColorRamp240();
        colorramp.setClassificationContext(rampcontext);

        lowerBoundary = null;
        upperBoundary = null;

        spl.info("Creating monthly textures...");

        // for each argument ( which sould be a an int for the month (1-12)
        for (String arg : arguments) {
            Integer month = Integer.parseInt(arg);
            String monthstring = String.format("%2d", month);
            spl.debug("Processing month " + monthstring + "...");

            Object[] objargs = {month};

            spl.debug("Loading data from DB...");
            String query = SQLReader.readSQLFile(FilePath.GET_TEXTURES_global_month, DBSchemaName.MASTER_SCHEMA_NAME);
            ResultSet rs = DBController.getResultSetPrepared(con, query,
              Constants.DB_FETCHSIZE_TEXTUE, objargs);
            spl.debug("Loading data from DB...done!");

            spl.debug("Processing data...");
            Textures text = new Textures("GlobalRadMonth-" + monthstring, bi,
              defaultExtrapolation, colorramp);
            text.readTexturesMonth(con, rs);
            spl.debug("Processing data...done!");

            spl.debug("Processing month " + monthstring + "...done!");
        }
        spl.info("Creating monthly textures...done!");
    }

    public void generateTexturesYearly() {
        this.isYearlyTextures = true;

        // establish DB connection
        try {
            setupTestConnection();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        // get bounds from DB
        if (lowerBoundary == null || upperBoundary == null) {
            ResultSet rs = null;
            String query = SQLReader.readSQLFile(FilePath.GET_BOUNDS_GLOBALRAD_YEAR,
              DBSchemaName.MASTER_SCHEMA_NAME);
            try {
                rs = DBController.getResultSetAndEx(con, query);
                rs.next();
                if (lowerBoundary == null)

                    lowerBoundary = rs.getInt(1);
                if (upperBoundary == null)

                    upperBoundary = rs.getInt(2);

            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, query);
            }
            DBController.close(rs);
        }

        spl.info("Settings for yearly texture generation:\n" + this.toString());

        // Classification context
        DefaultClassificationContext rampcontext = new DefaultClassificationContext();
        rampcontext.setLowerBound(lowerBoundary);
        rampcontext.setUpperBound(upperBoundary);
        HSVColorRamp240 colorramp = new HSVColorRamp240();
        colorramp.setClassificationContext(rampcontext);

        spl.info("Creating yearly textures...");
        Object[] month = {};
        spl.debug("Loading data from DB...");
        String query = SQLReader.readSQLFile(FilePath.GET_TEXTURES_global_year,
          DBSchemaName.MASTER_SCHEMA_NAME);

        ResultSet rs = DBController.getResultSetPrepared(con, query,
          Constants.DB_FETCHSIZE_TEXTUE, month);
        spl.debug("Loading data from DB...done!");

        spl.debug("Processing data...");
        Textures text = new Textures("GlobalRadYear", bi, defaultExtrapolation,
          colorramp);
        text.readTexturesYear(con, rs);
        spl.debug("Processing data...done!");

        spl.info("Creating yearly textures...done!");
    }

    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
    public void setLowerBoundary(int lowerBoundary) {
        this.lowerBoundary = lowerBoundary;
    }

    public void setUpperBoundary(int upperBoundary) {
        this.upperBoundary = upperBoundary;
    }

    public void setMonthArguments(List<String> arguments) {
        this.arguments = arguments;
    }

    public void setIsTruncadeMode(boolean isTruncateMode) {
        this.isTruncateMode = isTruncateMode;
    }

    public void setConenction(Connection con) {
        this.con = con;
        try {
            String[] urlSplit = con.getMetaData().getURL().split("/");
            String[] urlSplit2 = urlSplit[2].split(":");
            this.host = urlSplit2[0];
            this.port = Integer.parseInt(urlSplit2[1]);
            this.username = con.getMetaData().getUserName();
            this.dbname = con.getCatalog();
            this.password = "";
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public void setDbname(String dbname) {
        this.dbname = dbname;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // configure texture creation
    public void initializeStrategies() {
        // Interpolation
        BilinearInterpolationContext bicontext = new BilinearInterpolationContext();
        bicontext.setIterations(4);
        bi = new BilinearInterpolation();
        bi.setInterpolationContext(bicontext);

        // Extrapolation
        defaultExtrapolation = new DefaultExtrapolation();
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

    private void logUsage() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        parser.printUsage(baos);

        StringBuilder stb = new StringBuilder();
        stb.append("CLI usage: \n\n")
          .append("sunpot-texture OPTS ARGS\n\n")
          .append(baos.toString())
          .append("\n")
          .append("  Example: sunpot-texture" + parser.printExample(OptionHandlerFilter.ALL));
        spl.info(stb.toString());
    }

}
