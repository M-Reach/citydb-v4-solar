package cluster;

import org.junit.Assert;
import org.junit.Test;

public class ProcessingStatusTest {

    @Test
    public void fromStatusCodeTest() {
        int code = ProcessingStatus.DONE.statusCode();
        ProcessingStatus st = ProcessingStatus.fromStatusCode(code);
        Assert.assertEquals(ProcessingStatus.DONE, st);

        try {
            ProcessingStatus st2 = ProcessingStatus.fromStatusCode(8);
        } catch (IllegalArgumentException e) {
            Assert.assertEquals("Wrong statusCode of: 8", e.getMessage());
        }
    }
}
