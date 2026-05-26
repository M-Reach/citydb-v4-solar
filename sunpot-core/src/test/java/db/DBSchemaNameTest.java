package db;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

@Ignore("Requires PostgreSQL database (DBSchemaName initializes NodeType which needs DB)")
public class DBSchemaNameTest {

    @Test
    public void randomLowerCaseStringBoundedTest() {
        int stringLength = 6;
        String rnd = DBSchemaName.randomLowerCaseStringBounded(stringLength);
        Assert.assertEquals(stringLength, rnd.length(), 0);
        Assert.assertFalse(rnd.equals(DBSchemaName.randomLowerCaseStringBounded(stringLength)));
    }

    @Test
    public void dbSchemaNameTest() {
        System.out.println(DBSchemaName.getInstance().dbSchemaName());
    }
}
