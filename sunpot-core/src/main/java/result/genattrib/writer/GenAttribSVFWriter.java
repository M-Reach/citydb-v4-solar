package result.genattrib.writer;

import org.postgresql.copy.CopyIn;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import result.SkyViewFactorStatistics;
import util.NumberFormatUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Map;


public class GenAttribSVFWriter extends GenAttribWriter {
    // private members ----------------------------------------------------------
    private String attributeNameSuffix;
    private Map<Integer, SkyViewFactorStatistics> resultMap;

    // constructor --------------------------------------------------------------
    public GenAttribSVFWriter(String attributeName, char delimiter,
                              String attributeNameSuffix,
                              Map<Integer, SkyViewFactorStatistics> resultMap) {
        super(attributeName, delimiter);
        this.attributeNameSuffix = attributeNameSuffix;
        this.resultMap = resultMap;
    }

    public GenAttribSVFWriter(String attributeName, String attributeNameSuffix,
                              Map<Integer, SkyViewFactorStatistics> resultMap) {
        super(attributeName);
        this.attributeNameSuffix = attributeNameSuffix;
        this.resultMap = resultMap;
    }

    public GenAttribSVFWriter(String attributeName,
                              Map<Integer, SkyViewFactorStatistics> resultMap) {
        super(attributeName);
        this.resultMap = resultMap;
    }

    public GenAttribSVFWriter(String attributeName, char delimiter,
                              Map<Integer, SkyViewFactorStatistics> resultMap) {
        super(attributeName, delimiter);
        this.resultMap = resultMap;
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    @Override
    public void write(Connection con) throws SQLException {

        NumberFormat nf = NumberFormatUtil.numberFormatUS(3);

        if (con.getAutoCommit())
            con.setAutoCommit(false);

        CopyManager cm = new CopyManager((BaseConnection) con);
        CopyIn cin = cm.copyIn(this.getCopyIn());

        resultMap.forEach((cityObjectId, svfStats) -> {
            try {
                // min
                attributeNameSuffix = "_min";
                String strMin = this.getAttributeName() + attributeNameSuffix
                  + this.getDelimiter() + "3" + this.getDelimiter()
                  + nf.format(svfStats.getMin()) + this.getDelimiter()
                  + cityObjectId + System.lineSeparator();
                byte[] bytesMin = strMin.getBytes();
                cin.writeToCopy(bytesMin, 0, bytesMin.length);

                // max
                attributeNameSuffix = "_max";
                String strMax = this.getAttributeName() + attributeNameSuffix
                  + this.getDelimiter() + "3" + this.getDelimiter()
                  + nf.format(svfStats.getMax()) + this.getDelimiter()
                  + cityObjectId + System.lineSeparator();
                byte[] bytesMax = strMax.getBytes();
                cin.writeToCopy(bytesMax, 0, bytesMax.length);

                // avg
                attributeNameSuffix = "_avg";
                String strAvg = this.getAttributeName() + attributeNameSuffix
                  + this.getDelimiter() + "3" + this.getDelimiter()
                  + nf.format(svfStats.getAvg()) + this.getDelimiter()
                  + cityObjectId + System.lineSeparator();
                byte[] bytesAvg = strAvg.getBytes();
                cin.writeToCopy(bytesAvg, 0, bytesAvg.length);

                // median
                attributeNameSuffix = "_med";
                String strMedian = this.getAttributeName() + attributeNameSuffix
                  + this.getDelimiter() + "3" + this.getDelimiter()
                  + nf.format(svfStats.getMedian()) + this.getDelimiter()
                  + cityObjectId + System.lineSeparator();
                byte[] bytesMedian = strMedian.getBytes();
                cin.writeToCopy(bytesMedian, 0, bytesMedian.length);

            } catch (SQLException e) {
                util.ErrorHandler.handleSQLExeption(e);
            }
        });

        cin.endCopy();
        con.commit();

    }

    // private methods ----------------------------------------------------------

    // getter -------------------------------------------------------------------

    /**
     * @return the monthPostFix
     */
    public String getAttributeNameSuffix() {
        return attributeNameSuffix;
    }

    /**
     * @return the resultMap
     */
    public Map<Integer, SkyViewFactorStatistics> getResultMap() {
        return resultMap;
    }

    // setter -------------------------------------------------------------------

    /**
     * @return the monthPostFix
     */
    public void setAttributeNameSuffix(String attributeNameSuffix) {
        this.attributeNameSuffix = attributeNameSuffix;
    }

    /**
     * @param resultMap the resultMap to set
     */
    public void setResultMap(Map<Integer, SkyViewFactorStatistics> resultMap) {
        this.resultMap = resultMap;
    }
}
