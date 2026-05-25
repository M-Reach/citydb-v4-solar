package cluster;

import db.DBSchemaName;

import java.lang.management.ManagementFactory;

public class WorkerInfo {
    public String workerInfo() {
        StringBuilder stb = new StringBuilder();
        stb.append(DBSchemaName.getInstance().nodeType())
          .append("_")
          .append(DBSchemaName.getInstance().dbSchemaName())
          .append("_")
          .append(ManagementFactory.getRuntimeMXBean().getName());
        return stb.toString();
    }

    public String hostname() {
        return ManagementFactory.getRuntimeMXBean().getName().split("@")[1];
    }

    public int pid() {
        return Integer.valueOf(ManagementFactory.getRuntimeMXBean().getName().split("@")[0]);
    }
}
