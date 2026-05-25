package result.genattrib.writer;

import java.sql.Connection;
import java.sql.SQLException;


public abstract class GenAttribWriter {
    // private members ----------------------------------------------------------
    private String attributeName;
    private char delimiter = ';';
    private String copyIn;

    // constructor --------------------------------------------------------------
    public GenAttribWriter() {

    }

    public GenAttribWriter(String attributeName, char delimiter) {
        super();
        this.attributeName = attributeName;
        this.delimiter = delimiter;
        this.copyIn = makeCopyInString();
    }

    public GenAttribWriter(String attributeName) {
        super();
        this.attributeName = attributeName;
        this.copyIn = makeCopyInString();
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    public abstract void write(Connection con) throws SQLException;

    // private methods ----------------------------------------------------------
    // protected methods --------------------------------------------------------
    protected String makeCopyInString() {
        return "COPY citydb.cityobject_genericattrib(attrname,datatype,"
          + "realval,cityobject_id) FROM STDIN WITH DELIMITER '" + this.delimiter
          + "'";
    }

    // getter -------------------------------------------------------------------

    /**
     * @return the attributeName
     */
    public String getAttributeName() {
        return attributeName;
    }

    /**
     * @return the delimiter
     */
    public char getDelimiter() {
        return delimiter;
    }

    /**
     * @return the copyIn
     */
    public String getCopyIn() {
        return copyIn;
    }

    // setter -------------------------------------------------------------------

    /**
     * @param attributeName the attributeName to set
     */
    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    /**
     * @param delimiter the delimiter to set
     */
    public void setDelimiter(char delimiter) {
        this.delimiter = delimiter;
    }
}
