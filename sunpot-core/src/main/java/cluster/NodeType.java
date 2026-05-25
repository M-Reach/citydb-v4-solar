package cluster;

import db.DBController;
import db.DBSchemaName;
import org.citydb.api.registry.ObjectRegistry;
import util.Constants;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class NodeType {

    private NodeTypes nodetype;
    private final SunPotLogger spl = SunPotLogger.getInstance();
    private final String getSchemaStatusSQL = "SELECT status from "
      + DBSchemaName.MASTER_SCHEMA_NAME + ".schema_status;";

    private final int maxRetries = 200;
    private final int msWait = 1000;

    public NodeType() {
        setNodeType();
    }

    private void setNodeType() {

        Connection con = DBController.getConnection();
        nodetype = (NodeTypes) ObjectRegistry.getInstance().lookup(Constants.NODE_TYPE);

        spl.info("NodeType = " + nodetype);

        // If MASTER, continue
        if (nodetype == NodeTypes.MASTER) return;

        // If WORKER, wait until Master schema is ready
        if (nodetype == NodeTypes.WORKER) {
            spl.info("Waiting for MASTER schema to be ready...");
            if (!isMasterSchemaReady(con, maxRetries, msWait)) {
                DBController.close(con);
                spl.error("Error: MASTER schema not ready before timeout.");
                System.exit(1);
            }
            spl.info("Waiting for MASTER schema to be ready...done!");
        }
        DBController.close(con);
    }

    public NodeTypes getNodetype() {
        return nodetype;
    }

    public void setNodetype(NodeTypes nodetype) {
        this.nodetype = nodetype;
    }

    /**
     * Test if MASTER schema is ready for n reties while waiting n ms between retires.
     *
     * @param con
     * @param maxRetries       Number of retries before retuning false
     * @param waitBetweenTries Time in ms to wait between checks
     * @return
     */
    private boolean isMasterSchemaReady(Connection con, int maxRetries, int waitBetweenTries) {
        while (maxRetries > 0) {
            if (getSchemaStatus(con) == 1) return true;

            // Master schema is not ready, wait
            try {
                spl.info("Wait " + waitBetweenTries / 1000 + " s " +
                  "for completion of MASTER schema, retries left: " + maxRetries);
                Thread.sleep(waitBetweenTries);
            } catch (InterruptedException e) {
                spl.log(e.fillInStackTrace());
            }
            maxRetries--;
        }
        return false;
    }

    /**
     * Checks if the MASTER schema exists and queries the schema status from MASTERSCHEMANAME.status.
     *
     * @param con
     * @return 0, if MASTER schema/table is not found or
     */
    private int getSchemaStatus(Connection con) {
        int status = 0;
        ResultSet rs = null;
        try {
            rs = DBController.getResultSetAndEx(con, getSchemaStatusSQL);
            rs.next();
            status = rs.getInt(1);
        } catch (SQLException e) {
            spl.info("MASTER schema or status table not found, please wait and retry.");
        } finally {
            if (rs != null)
                DBController.close(rs);
        }
        return status;
    }
}
