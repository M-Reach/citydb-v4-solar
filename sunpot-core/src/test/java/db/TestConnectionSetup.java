package db;

import org.citydb.api.registry.ObjectRegistry;
import util.Constants;


public class TestConnectionSetup {

    // class methods ------------------------------------------------------------
    public static void setupTestConnection(TestConnection tc) {
        ObjectRegistry.getInstance().register(Constants.TestConObjName, tc);
    }
}
