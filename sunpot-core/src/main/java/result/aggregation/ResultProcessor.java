package result.aggregation;

import java.sql.Connection;


public interface ResultProcessor {

    /**
     * Aggregates results and writes them to database.
     */
    void aggregateAndWriteToDB();

    /**
     * Aggregates results and writes them to database.
     *
     * @param con <code>Connection</code> to the database.
     */
    void aggregateAndWriteToDB(Connection con);
}
