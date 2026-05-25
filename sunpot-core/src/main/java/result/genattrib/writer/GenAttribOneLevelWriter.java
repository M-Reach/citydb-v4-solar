package result.genattrib.writer;

import org.postgresql.copy.CopyIn;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import util.NumberFormatUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Map;


public class GenAttribOneLevelWriter extends GenAttribWriter {

    // private members ----------------------------------------------------------
    private Map<Integer, Double> resultMap;

    // constructor --------------------------------------------------------------
    public GenAttribOneLevelWriter(String attributeName,
                                   Map<Integer, Double> resultMap) {
        super(attributeName);
        this.resultMap = resultMap;
    }

    public GenAttribOneLevelWriter(String attributeName, char delimiter,
                                   Map<Integer, Double> resultMap) {
        super(attributeName, delimiter);
        this.resultMap = resultMap;
    }

    // class methods ------------------------------------------------------------

    // public methods -----------------------------------------------------------
    /*
     * (non-Javadoc)
     * @see result.genattrib.GenAttribWriter#write(java.sql.Connection)
     */
    @Override
    public void write(Connection con) throws SQLException {

        NumberFormat nf = NumberFormatUtil.numberFormatUS(3);

        if (con.getAutoCommit())
            con.setAutoCommit(false);

        CopyManager cm = new CopyManager((BaseConnection) con);
        CopyIn cin = cm.copyIn(this.getCopyIn());

        resultMap.forEach((cityObjectId, value) -> {
            String str = this.getAttributeName() + this.getDelimiter() + "3"
              + this.getDelimiter() + nf.format(value) + this.getDelimiter()
              + cityObjectId + System.lineSeparator();
            byte[] bytes = str.getBytes();
            try {
                cin.writeToCopy(bytes, 0, bytes.length);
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
     * @return the resultMap
     */
    public Map<Integer, Double> getResultMap() {
        return resultMap;
    }

    // setter -------------------------------------------------------------------

    /**
     * @param resultMap the resultMap to set
     */
    public void setResultMap(Map<Integer, Double> resultMap) {
        this.resultMap = resultMap;
    }
}
