package cluster;

import org.junit.Ignore;
import org.junit.Test;

@Ignore("Requires PostgreSQL database")
public class NodeTypeTest {

    // Tests ------------------------------------------------------------------
    @Test
    public void NodeTypeTest() {
        NodeType nt = new NodeType();
        System.out.println(nt.getNodetype());
    }
}
