package result.genattrib.writer;

import org.postgresql.copy.CopyIn;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import util.NumberFormatUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Map;


public class GenAttribTwoLevelWriter extends GenAttribWriter {
    // private members ----------------------------------------------------------
    private String attributeNameSuffix;
    private Map<Integer, Map<Integer, Double>> resultMap;

    // constructor --------------------------------------------------------------
    public GenAttribTwoLevelWriter(String attributeName, char delimiter,
                                   String attributeNameSuffix,
                                   Map<Integer, Map<Integer, Double>> resultMap) {
        super(attributeName, delimiter);
        this.attributeNameSuffix = attributeNameSuffix;
        this.resultMap = resultMap;
    }

    public GenAttribTwoLevelWriter(String attributeName,
                                   String attributeNameSuffix,
                                   Map<Integer, Map<Integer, Double>> resultMap) {
        super(attributeName);
        this.attributeNameSuffix = attributeNameSuffix;
        this.resultMap = resultMap;
    }

    public GenAttribTwoLevelWriter(String attributeName,
                                   Map<Integer, Map<Integer, Double>> resultMap) {
        super(attributeName);
        this.resultMap = resultMap;
    }

    public GenAttribTwoLevelWriter(String attributeName, char delimiter,
                                   Map<Integer, Map<Integer, Double>> resultMap) {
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

        resultMap.forEach((cityObjectId, monthMap) -> {
            monthMap.forEach((month, value) -> {
                String str = this.getAttributeName() + attributeNameSuffix
                  + String.format("%02d", month) + this.getDelimiter() + "3"
                  + this.getDelimiter() + nf.format(value) + this.getDelimiter()
                  + cityObjectId + System.lineSeparator();
                byte[] bytes = str.getBytes();
                try {
                    cin.writeToCopy(bytes, 0, bytes.length);
                } catch (SQLException e) {
                    util.ErrorHandler.handleSQLExeption(e);
                }
            });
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
    public Map<Integer, Map<Integer, Double>> getResultMap() {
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
    public void setResultMap(Map<Integer, Map<Integer, Double>> resultMap) {
        this.resultMap = resultMap;
    }
}
