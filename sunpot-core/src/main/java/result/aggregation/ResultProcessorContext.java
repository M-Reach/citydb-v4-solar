package result.aggregation;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Iterator;


@SuppressWarnings("serial")
public class ResultProcessorContext extends ArrayList<ResultProcessor> {
    // private members ----------------------------------------------------------

    /**
     * Executes the currently available aggregation and DB writing algorithms. If
     * no algorithm is available, nothing happens.
     */
    public void run() {
        Iterator<ResultProcessor> iterator = iterator();
        while (iterator.hasNext()) {
            iterator.next().aggregateAndWriteToDB();
        }
    }

    /**
     * Executes the currently available aggregation and DB writing algorithms. If
     * no algorithm is available, nothing happens.
     *
     * @param con <code>Connection</code> of the database to write on.
     */
    public void run(Connection con) {
        Iterator<ResultProcessor> iterator = iterator();
        while (iterator.hasNext()) {
            iterator.next().aggregateAndWriteToDB(con);
        }
    }

    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------

}
