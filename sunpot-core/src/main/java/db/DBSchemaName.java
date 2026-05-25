package db;

import cluster.NodeType;
import cluster.NodeTypes;
import util.Constants;

import java.util.Random;

/**
 * Hold the DB Schema name. The DBSchemaName is determined based on the {@link NodeType}.
 */
public final class DBSchemaName implements Constants {

    public final static String MASTER_SCHEMA_NAME = "sunpot";
    public final static String PUBLIC_SCHEMA_NAME = "public";
    public final static String CITYDB_SCHEMA_NAME = "citydb";
    private final static int WORKER_SCHEMA_SUFFIX_LENGTH = 4;
    public final static char WORKER_SCHEMA_SUFFIX_SEPARATOR = '_';
    private final static NodeType NODETYPE = new NodeType();
    private final static DBSchemaName INSTANCE = new DBSchemaName();

    private String dbSchemaName;

    private DBSchemaName() {

        if (NODETYPE.getNodetype() == NodeTypes.MASTER) {
            this.dbSchemaName = MASTER_SCHEMA_NAME;
        }

        if (NODETYPE.getNodetype() == NodeTypes.WORKER) {
            this.dbSchemaName = MASTER_SCHEMA_NAME + WORKER_SCHEMA_SUFFIX_SEPARATOR +
              DBSchemaName.randomLowerCaseStringBounded(WORKER_SCHEMA_SUFFIX_LENGTH);
        }
    }

    /**
     * Generates a random String of letter a - z only with given length.
     *
     * @param stringLength Length of the random String.
     */
    public static String randomLowerCaseStringBounded(int stringLength) {

        int leftLimit = 97; // letter 'a'
        int rightLimit = 122; // letter 'z'
        Random random = new Random();
        StringBuilder buffer = new StringBuilder(stringLength);
        for (int i = 0; i < stringLength; i++) {
            int randomLimitedInt = leftLimit + (int)
              (random.nextFloat() * (rightLimit - leftLimit + 1));
            buffer.append((char) randomLimitedInt);
        }
        return buffer.toString();
    }

    public String dbSchemaName() {
        return dbSchemaName;
    }

    public NodeTypes nodeType() {
        return NODETYPE.getNodetype();
    }

    public synchronized static DBSchemaName getInstance() {
        return INSTANCE;
    }
}
