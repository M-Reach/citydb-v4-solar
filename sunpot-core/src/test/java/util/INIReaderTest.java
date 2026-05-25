package util;

import org.ini4j.Ini;
import org.ini4j.IniPreferences;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.prefs.Preferences;

public class INIReaderTest {

    @Test
    public void readINITest() {
        String filename = TestConstants.TEST_SETTINGS_INI_PATH;

        Ini ini = null;
        try {
            ini = new Ini(new File(filename));

        } catch (IOException e) {
            e.printStackTrace();
        }
        Preferences prefs = new IniPreferences(ini);
        System.out.println("db user = " + prefs.node("db").get("user", null));
    }
}
