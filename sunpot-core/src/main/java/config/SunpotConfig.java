package config;

import calibration.source.DataSource;
import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import geometry.BBox;
import octree.IndexMapping;
import octree.OctreeConfig;
import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.log.LogLevel;
import org.postgis.PGbox2d;
import util.ErrorHandler;
import util.FilePath;
import util.log.SunPotLogger;

import javax.xml.bind.JAXB;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;

@XmlRootElement(name = "SunPotConfig", namespace = "http://sunpot.de/")
@XmlType(propOrder = {"host", "port", "dbname", "username", "password",
  "SRID", "LAT", "LON", "sunPointDistance", "year", "leapYear", "stepDays",
  "stepHours", "timezone", "hemispherePointDistance", "stepAzimut",
  "stepZenit", "angleOffset", "gridPointDistance", "gridPointOffset",
  "indexConfigList", "indexMap", "reshapeBBox", "transmissivityInitialValues",
  "tolerancePercent", "dataSource", "csvPath", "tilelength", "dgmLength", "readWalls", "readRoofs",
  "writeSurfaces", "corePoolSize", "maxPoolSize", "poolSizeAdaptionStrategy",
  "queueSize", "writeTriangles", "writeStats", "testrun",
  "timeStampLog", "logLevel", "shadowingFeatures", "calcGMLIDs"})
public class SunpotConfig {

    // Logger
    SunPotLogger spl = SunPotLogger.getInstance();

    // private members ----------------------------------------------------------
    private String host;
    private int port;
    private String dbname;
    private String username;
    private String password;

    // logger: Should the logger create new files with time stamp or not?
    private boolean timeStampLog = true;

    private LogLevel logLevel = LogLevel.INFO;

    // location
    private int SRID;
    private double LAT;
    private double LON;

    // sun
    private double sunPointDistance = 1.0E8;
    private int year;
    private boolean isLeapYear;
    private int stepDays;
    private float stepHours;
    private int timezone;

    // hemisphere
    private double hemispherePointDistance = 1.0E8;
    private float stepAzimut;
    private double stepZenit;
    private double angleOffset;

    // pointgrad on surfaces
    private int gridPointDistance;
    private double gridPointOffset;

    // octree
    private IndexMapping indexMap;
    private ArrayList<OctreeConfig> indexConfigList;
    private boolean reshapeBBox = false;

    // NASA calibration
    private double transmissivityInitialValues;
    private double tolerancePercent;
    private DataSource dataSource;
    private String csvPath;

    // Configure calculation for wall and/or roof surfaces
    private boolean readWalls = true;
    private boolean readRoofs = true;

    // Debug
    private boolean writeTriangles = false;
    private boolean writeSurfaces = false;
    private boolean writeStats = false;
    private int testrun = 0;

    private int maxPoolSize = Runtime.getRuntime().availableProcessors();
    private int corePoolSize = maxPoolSize / 2;
    private PoolSizeAdaptationStrategy poolSizeAdaptionStrategy = PoolSizeAdaptationStrategy.AGGRESSIVE;
    private int queueSize = 10;

    // Tiling
    private double tilelength;
    private double dgmLength;

    // ShadowingFeatures
    private ArrayList<ShadowingFeature> shadowingFeatures;

    // Building GMLIDs to compute
    private ArrayList<String> calcGMLIDs;

    // constructor --------------------------------------------------------------
    public SunpotConfig() {
    }

    public SunpotConfig(String host, int port, String dbname, String username, String password,
                        boolean timeStampLog, LogLevel logLevel,
                        int SRID, double LAT, double LON, double sunPointDistance, int year, boolean isLeapYear,
                        int stepDays, float stepHours, int timezone,
                        double hemispherePointDistance, float stepAzimut, double stepZenit, double angleOffset,
                        int gridPointDistance, double gridPointOffset,
                        ArrayList<OctreeConfig> indexConfigList, IndexMapping indexMap, boolean reshapeBBox,
                        double transmissivityInitialValues, double tolerancePercent,
                        DataSource dataSource, String csvPath, boolean readWalls, boolean readRoofs, boolean writeTriangles,
                        boolean writeSurfaces, boolean writeStats, int testrun, int maxPoolSize, int corePoolSize,
                        PoolSizeAdaptationStrategy poolSizeAdaptionStrategy, int queueSize,
                        double tilelength, double dgmLength, ArrayList<ShadowingFeature> shadowingFeatures,
                        ArrayList<String> calcGMLIDs) {
        this.host = host;
        this.port = port;
        this.dbname = dbname;
        this.username = username;
        this.password = password;
        this.timeStampLog = timeStampLog;
        this.logLevel = logLevel;
        this.SRID = SRID;
        this.LAT = LAT;
        this.LON = LON;
        this.sunPointDistance = sunPointDistance;
        this.year = year;
        this.isLeapYear = isLeapYear;
        this.stepDays = stepDays;
        this.stepHours = stepHours;
        this.timezone = timezone;
        this.hemispherePointDistance = hemispherePointDistance;
        this.stepAzimut = stepAzimut;
        this.stepZenit = stepZenit;
        this.angleOffset = angleOffset;
        this.gridPointDistance = gridPointDistance;
        this.gridPointOffset = gridPointOffset;
        this.indexConfigList = indexConfigList;
        this.indexMap = indexMap;
        this.reshapeBBox = reshapeBBox;
        this.transmissivityInitialValues = transmissivityInitialValues;
        this.tolerancePercent = tolerancePercent;
        this.dataSource = dataSource;
        this.csvPath = csvPath;
        this.readWalls = readWalls;
        this.readRoofs = readRoofs;
        this.writeTriangles = writeTriangles;
        this.writeSurfaces = writeSurfaces;
        this.writeStats = writeStats;
        this.testrun = testrun;
        this.maxPoolSize = maxPoolSize;
        this.corePoolSize = corePoolSize;
        this.poolSizeAdaptionStrategy = poolSizeAdaptionStrategy;
        this.queueSize = queueSize;
        this.tilelength = tilelength;
        this.dgmLength = dgmLength;
        this.shadowingFeatures = shadowingFeatures;
        this.calcGMLIDs = calcGMLIDs;
    }

    // getter -------------------------------------------------------------------
    @XmlElement(name = "Location-SRID", namespace = "http://sunpot.de/")
    public int getSRID() {
        return SRID;
    }

    @XmlElement(name = "Location-LAT", namespace = "http://sunpot.de/")
    public double getLAT() {
        return LAT;
    }

    @XmlElement(name = "Location-LON", namespace = "http://sunpot.de/")
    public double getLON() {
        return LON;
    }

    @XmlElement(name = "DB-host", namespace = "http://sunpot.de/")
    public String getHost() {
        return host;
    }

    @XmlElement(name = "DB-port", namespace = "http://sunpot.de/")
    public int getPort() {
        return port;
    }

    @XmlElement(name = "DB-dbname", namespace = "http://sunpot.de/")
    public String getDbname() {
        return dbname;
    }

    @XmlElement(name = "DB-username", namespace = "http://sunpot.de/")
    public String getUsername() {
        return username;
    }

    @XmlElement(name = "DB-password", namespace = "http://sunpot.de/")
    public String getPassword() {
        return password;
    }

    @XmlElement(name = "LOG-timeStampLog", namespace = "http://sunpot.de/")
    public boolean isTimeStampLog() {
        return timeStampLog;
    }

    @XmlElement(name = "LOG-LogLevel", namespace = "http://sunpot.de/")
    public LogLevel getLogLevel() {
        return logLevel;
    }

    @XmlElement(name = "SUN-pointDistance", namespace = "http://sunpot.de/")
    public double getSunPointDistance() {
        return sunPointDistance;
    }

    @XmlElement(name = "SUN-year", namespace = "http://sunpot.de/")
    public int getYear() {
        return year;
    }

    @XmlElement(name = "SUN-isLeapYear", namespace = "http://sunpot.de/")
    public boolean isLeapYear() {
        return isLeapYear;
    }

    @XmlElement(name = "SUN-stepDays", namespace = "http://sunpot.de/")
    public int getStepDays() {
        return stepDays;
    }

    @XmlElement(name = "SUN-stepHours", namespace = "http://sunpot.de/")
    public float getStepHours() {
        return stepHours;
    }

    @XmlElement(name = "SUN-timezone", namespace = "http://sunpot.de/")
    public int getTimezone() {
        return timezone;
    }

    @XmlElement(name = "HEMISPHERE-pointDistance", namespace = "http://sunpot.de/")
    public double getHemispherePointDistance() {
        return hemispherePointDistance;
    }

    @XmlElement(name = "HEMISPHERE-stepAzimut", namespace = "http://sunpot.de/")
    public float getStepAzimut() {
        return stepAzimut;
    }

    @XmlElement(name = "HEMISPHERE-stepZenit", namespace = "http://sunpot.de/")
    public double getStepZenit() {
        return stepZenit;
    }

    @XmlElement(name = "HEMISPHERE-stepAngleOffset", namespace = "http://sunpot.de/")
    public double getAngleOffset() {
        return angleOffset;
    }

    @XmlElement(name = "POINTGRID-gridPointDistance", namespace = "http://sunpot.de/")
    public int getGridPointDistance() {
        return gridPointDistance;
    }

    @XmlElement(name = "POINTGRID-gridPointOffset", namespace = "http://sunpot.de/")
    public double getGridPointOffset() {
        return gridPointOffset;
    }

    @XmlElement(name = "CALIBRATION-initialTransmissivity", namespace = "http://sunpot.de/")
    public double getTransmissivityInitialValues() {
        return transmissivityInitialValues;
    }

    @XmlElement(name = "CALIBRATION-tolerance", namespace = "http://sunpot.de/")
    public double getTolerancePercent() {
        return tolerancePercent;
    }

    @XmlElement(name = "CALIBRATION-dataSource", namespace = "http://sunpot.de/")
    public DataSource getDataSource() {
        return dataSource;
    }

    @XmlElement(name = "CALIBRATION-csvPath", namespace = "http://sunpot.de/")
    public String getCsvPath() {
        return csvPath;
    }

    @XmlElement(name = "CONFIG-readWalls", namespace = "http://sunpot.de/")
    public boolean isReadWalls() {
        return readWalls;
    }

    @XmlElement(name = "CONFIG-readRoofs", namespace = "http://sunpot.de/")
    public boolean isReadRoofs() {
        return readRoofs;
    }

    @XmlElement(name = "INDEX-Mappings", namespace = "http://sunpot.de/")
    public IndexMapping getIndexMap() {
        return indexMap;
    }

    @XmlElement(name = "INDEX-ReshapeBBox", namespace = "http://sunpot.de/")
    public boolean isReshapeBBox() {
        return reshapeBBox;
    }

    @XmlElementWrapper(name = "INDEX-Configs", namespace = "http://sunpot.de/")
    @XmlElement(name = "INDEX-Config", namespace = "http://sunpot.de/")
    public ArrayList<OctreeConfig> getIndexConfigList() {
        return indexConfigList;
    }

    // Convenience getters/setters for the first OctreeConfig (used by sunpot-plugin GUI)
    @javax.xml.bind.annotation.XmlTransient
    public int getOctreeLevel() {
        if (indexConfigList != null && !indexConfigList.isEmpty()) {
            return indexConfigList.get(0).getMaxlevels();
        }
        return 9;
    }

    public void setOctreeLevel(int level) {
        if (indexConfigList != null && !indexConfigList.isEmpty()) {
            indexConfigList.get(0).setMaxlevels(level);
        }
    }

    @javax.xml.bind.annotation.XmlTransient
    public int getOctreeMaxElem() {
        if (indexConfigList != null && !indexConfigList.isEmpty()) {
            return indexConfigList.get(0).getMaxElements();
        }
        return 10;
    }

    public void setOctreeMaxElem(int maxElem) {
        if (indexConfigList != null && !indexConfigList.isEmpty()) {
            indexConfigList.get(0).setMaxElements(maxElem);
        }
    }

    @XmlElement(name = "DEBUG-writeTriangles", namespace = "http://sunpot.de/")
    public boolean isWriteTriangles() {
        return writeTriangles;
    }

    @XmlElement(name = "CONFIG-writeSurfaces", namespace = "http://sunpot.de/")
    public boolean isWriteSurfaces() {
        return writeSurfaces;
    }

    @XmlElement(name = "DEBUG-writeTriangleStats", namespace = "http://sunpot.de/")
    public boolean isWriteStats() {
        return writeStats;
    }

    @XmlElement(name = "CONFIG-testrun", namespace = "http://sunpot.de/")
    public int getTestrun() {
        return testrun;
    }

    @XmlElement(name = "CONFIG-corePoolSize", namespace = "http://sunpot.de/")
    public int getCorePoolSize() {
        return corePoolSize;
    }

    @XmlElement(name = "CONFIG-maxPoolSize", namespace = "http://sunpot.de/")
    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    @XmlElement(name = "CONFIG-PoolSizeAdaptionStrategy", namespace = "http://sunpot.de/")
    public PoolSizeAdaptationStrategy getPoolSizeAdaptionStrategy() {
        return poolSizeAdaptionStrategy;
    }

    @XmlElement(name = "CONFIG-queueSize", namespace = "http://sunpot.de/")
    public int getQueueSize() {
        return queueSize;
    }

    @XmlElement(name = "TILING-tileLength", namespace = "http://sunpot.de/")
    public double getTilelength() {
        return tilelength;
    }

    @XmlElement(name = "TILING-dgmLength", namespace = "http://sunpot.de/")
    public double getDgmLength() {
        return dgmLength;
    }

    /**
     * Returns a {@link ArrayList} of {@link ShadowingFeature} or
     * <code>null</code>.
     */
    @XmlElementWrapper(name = "INTERSECTION-ShadowingFeatures", namespace = "http://sunpot.de/")
    @XmlElement(name = "INTERSECTION-ShadowingFeature", namespace = "http://sunpot.de/")
    public ArrayList<ShadowingFeature> getShadowingFeatures() {
        return shadowingFeatures;
    }

    /**
     * Returns a a {@link ArrayList} of GMLIDs to run the calculation for or
     * <code>null</code>. If <code>null</code> or empty, all building features are
     * used.
     */
    @XmlElementWrapper(name = "CALC-Features", namespace = "http://sunpot.de/")
    @XmlElement(name = "CALC-Feature", namespace = "http://sunpot.de/")
    public ArrayList<String> getCalcGMLIDs() {
        return calcGMLIDs;
    }

    // setter -------------------------------------------------------------------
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

    public void setPassword(String password) {
        this.password = password;
    }

    public void setTimeStampLog(boolean timeStampLog) {
        this.timeStampLog = timeStampLog;
    }

    public void setSRID(int sRID) {
        SRID = sRID;
    }

    public void setLAT(double lAT) {
        LAT = lAT;
    }

    public void setLON(double lON) {
        LON = lON;
    }

    public void setSunPointDistance(double sunPointDistance) {
        this.sunPointDistance = sunPointDistance;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setLeapYear(boolean isLeapYear) {
        this.isLeapYear = isLeapYear;
    }

    public void setStepDays(int stepDays) {
        this.stepDays = stepDays;
    }

    public void setStepHours(float stepHours) {
        this.stepHours = stepHours;
    }

    public void setTimezone(int timezone) {
        this.timezone = timezone;
    }

    public void setHemispherePointDistance(double hemispherePointDistance) {
        this.hemispherePointDistance = hemispherePointDistance;
    }

    public void setStepAzimut(float stepAzimut) {
        this.stepAzimut = stepAzimut;
    }

    public void setStepZenit(double stepZenit) {
        this.stepZenit = stepZenit;
    }

    public void setAngleOffset(double angleOffset) {
        this.angleOffset = angleOffset;
    }

    public void setGridPointDistance(int gridPointDistance) {
        this.gridPointDistance = gridPointDistance;
    }

    public void setGridPointOffset(double gridPointOffset) {
        this.gridPointOffset = gridPointOffset;
    }

    public void setTransmissivityInitialValues(
      double transmissivityInitialValues) {
        this.transmissivityInitialValues = transmissivityInitialValues;
    }

    public void setTolerancePercent(double tolerancePercent) {
        this.tolerancePercent = tolerancePercent;
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void setCsvPath(String csvPath) {
        this.csvPath = csvPath;
    }

    public void setReadWalls(boolean readWalls) {
        this.readWalls = readWalls;
    }

    public void setReadRoofs(boolean readRoofs) {
        this.readRoofs = readRoofs;
    }

    public void setTilelength(double tilelength) {
        this.tilelength = tilelength;
    }

    public void setDgmLength(double dgmLength) {
        this.dgmLength = dgmLength;
    }

    public void setSrid(int srid) {
        this.SRID = srid;
    }

    public void setWriteTriangles(boolean writeTriangles) {
        this.writeTriangles = writeTriangles;
    }

    public void setWriteSurfaces(boolean writeSurfaces) {
        this.writeSurfaces = writeSurfaces;
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public void setPoolSizeAdaptionStrategy(
      PoolSizeAdaptationStrategy poolSizeAdaptionStrategy) {
        this.poolSizeAdaptionStrategy = poolSizeAdaptionStrategy;
    }

    public void setQueueSize(int queueSize) {
        this.queueSize = queueSize;
    }

    public void setShadowingFeatures(
      ArrayList<ShadowingFeature> shadowingFeatures) {
        this.shadowingFeatures = shadowingFeatures;
    }

    public void setCalcGMLIDs(ArrayList<String> calcGMLIDs) {
        this.calcGMLIDs = calcGMLIDs;
    }

    public void setWriteStats(boolean writeStats) {
        this.writeStats = writeStats;
    }

    public void setTestrun(int testrun) {
        this.testrun = testrun;
    }

    public void setIndexConfigList(ArrayList<OctreeConfig> indexConfigList) {
        this.indexConfigList = indexConfigList;
    }

    public void setIndexMap(IndexMapping indexMap) {
        this.indexMap = indexMap;
    }

    public void setReshapeBBox(boolean reshapeBBox) {
        this.reshapeBBox = reshapeBBox;
    }

    public void setLogLevel(LogLevel logLevel) {
        this.logLevel = logLevel;
    }


    // class methods ------------------------------------------------------------
    public static void marshal(SunpotConfig spc, File file) {
        JAXB.marshal(spc, file);
    }

    public static SunpotConfig unmarshal(File file) {
        return JAXB.unmarshal(file, SunpotConfig.class);
    }

    // public methods -----------------------------------------------------------

    /**
     * Returns a {@link EnumSet} of all {@link ShadowingFeatureType}s listed in
     * the {@link SunpotConfig}.
     *
     * @return the <code>EnumSet</code>
     */
    public EnumSet<ShadowingFeatureType> getShadowingFeatureTypes() {
        EnumSet<ShadowingFeatureType> es = EnumSet
          .noneOf(ShadowingFeatureType.class);

        if (shadowingFeatures != null) {
            for (ShadowingFeature sF : shadowingFeatures) {
                es.add(sF.getType());
            }
        }
        return es;
    }

    public void marshal(File file) {
        JAXB.marshal(this, file);
    }

    public void marshal(OutputStream xml) {
        JAXB.marshal(this, xml);
    }

    /**
     * Get a default config XML as {@link String}
     *
     * @param withDBCredentials include/exclude DB credentials
     * @return config XML as {@link String}
     */
    public String defaultConfig(boolean withDBCredentials) {

        SunpotConfig spc = null;
        if (withDBCredentials) {
            InputStream in = this.getClass()
              .getResourceAsStream(FilePath.CONFIG_DEFAULT_FULL.getPath());
            spc = JAXB.unmarshal(in, SunpotConfig.class);
        } else {
            InputStream in = this.getClass()
              .getResourceAsStream(FilePath.CONFIG_DEFAULT_NODB.getPath());
            spc = JAXB.unmarshal(in, SunpotConfig.class);
        }

        System.out.println(spc);
        String xml = null;
        JAXB.marshal(spc, xml);
        return xml;
    }

    /**
     * Get a default config as {@link SunpotConfig}
     *
     * @param withDBCredentials include/exclude DB credentials
     * @return config as {@link SunpotConfig}
     */
    public SunpotConfig getDefaultConfig(boolean withDBCredentials) {

        SunpotConfig spc = null;
        if (withDBCredentials) {
            InputStream in = this.getClass()
              .getResourceAsStream(FilePath.CONFIG_DEFAULT_FULL.getPath());
            spc = JAXB.unmarshal(in, SunpotConfig.class);
        } else {
            InputStream in = this.getClass()
              .getResourceAsStream(FilePath.CONFIG_DEFAULT_NODB.getPath());
            spc = JAXB.unmarshal(in, SunpotConfig.class);
        }
        return spc;
    }

    @Override
    public String toString() {
        return "SunpotConfig{" +
          "host='" + host + '\'' +
          ", port=" + port +
          ", dbname='" + dbname + '\'' +
          ", username='" + username + '\'' +
          ", password='" + password + '\'' +
          ", timeStampLog=" + timeStampLog +
          ", SRID=" + SRID +
          ", LAT=" + LAT +
          ", LON=" + LON +
          ", sunPointDistance=" + sunPointDistance +
          ", year=" + year +
          ", isLeapYear=" + isLeapYear +
          ", stepDays=" + stepDays +
          ", stepHours=" + stepHours +
          ", timezone=" + timezone +
          ", hemispherePointDistance=" + hemispherePointDistance +
          ", stepAzimut=" + stepAzimut +
          ", stepZenit=" + stepZenit +
          ", angleOffset=" + angleOffset +
          ", gridPointDistance=" + gridPointDistance +
          ", gridPointOffset=" + gridPointOffset +
          ", indexConfig" + indexConfigList +
          ", indexMapping" + indexMap +
          ", transmissivityInitialValues=" + transmissivityInitialValues +
          ", tolerancePercent=" + tolerancePercent +
          ", dataSource=" + dataSource +
          ", csvPath=" + csvPath +
          ", readWalls=" + readWalls +
          ", readRoofs=" + readRoofs +
          ", writeTriangles=" + writeTriangles +
          ", writeSurfaces=" + writeSurfaces +
          ", writeStats=" + writeStats +
          ", maxPoolSize=" + maxPoolSize +
          ", corePoolSize=" + corePoolSize +
          ", poolSizeAdaptionStrategy=" + poolSizeAdaptionStrategy +
          ", queueSize=" + queueSize +
          ", tilelength=" + tilelength +
          ", dgmLength=" + dgmLength +
          ", shadowingFeatures=" + shadowingFeatures +
          ", calcGMLIDs=" + calcGMLIDs +
          '}';
    }

    public boolean isValid() {
        if (LAT == 0 && LON == 0) {
            spl.warn("Midpoint LAT/LON not set in config.");
            getMidPointFromDB();
        }

        if (tilelength <= 0 || dgmLength <= 0) {
            spl.error("Tiling lengh or dgm length <= 0");
            return false;
        }

        if (tilelength >= dgmLength) {
            spl.warn("Tiling length >= DGMlength!");
        }

        if (shadowingFeatures == null) {
            spl.error("No Shadowing Features specified in Sunpot Config!");
            return false;
        }

        if (SRID <= 0) {
            spl.warn("SRID <= 0!");
            return false;
        }

        if (!sridMatchesDBSrid()) {
            spl.error("SunpotConfig SRID does not match DB SRID!");
            return false;
        }

        if (corePoolSize > maxPoolSize) {
            spl.error("CorePoolSize must be <= MaxPoolSize!");
            return false;
        }
        return true;
    }

    public void setSRIDfromDB(Connection con) {
        SRID = DBController.get3DCityDBSrid(con);
    }

    public void setSRIDfromDB() {
        Connection con = DBController.getConnection();
        SRID = DBController.get3DCityDBSrid(con);
        DBController.close(con);
    }

    private boolean sridMatchesDBSrid(Connection con) {
        if (DBController.get3DCityDBSrid(con) == SRID)
            return true;
        return false;
    }

    private boolean sridMatchesDBSrid() {
        Connection con = DBController.getConnection();
        boolean ret = false;
        if (DBController.get3DCityDBSrid(con) == SRID)
            ret = true;
        DBController.close(con);
        return ret;
    }

    /**
     * Query the center of the BBox of all Buildings of the 3DCityDB.
     * The method requires LoD2MultiSurface Buildings WITH GroundSurfaces.
     * LAT and LON in {@link SunpotConfig} are set by this method.
     */
    private void getMidPointFromDB() {
        if (LAT == 0 && LON == 0) {
            spl.info("Calculating mid point of all buildings...");
            Connection con = DBController.getConnection();
            String sql = SQLReader.readSQLFile(FilePath.GET_MID_POINT_OF_BUILDINGS, DBSchemaName.MASTER_SCHEMA_NAME);
            ResultSet rs = DBController.getResultSet(con, sql);
            try {
                rs.next();
                BBox bBox = new BBox(new PGbox2d(rs.getString(1)));
                LAT = (bBox.getYmin() + bBox.getYmax()) / 2.0;
                LON = (bBox.getXmin() + bBox.getXmax()) / 2.0;

                spl.info("Mid point: (" + LAT + ", " + LON + ")");
            } catch (SQLException e) {
                ErrorHandler.handleSQLExeption(e, sql);
            }
            DBController.close(con);
            spl.info("Calculating mid point of all buildings...done!");
        }
    }
}
