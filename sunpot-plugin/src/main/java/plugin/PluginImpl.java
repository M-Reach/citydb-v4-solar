package plugin;

import gui.PluginView;
import org.citydb.api.controller.ApplicationStarter;
import org.citydb.api.plugin.Plugin;
import org.citydb.api.plugin.extension.view.View;
import org.citydb.api.plugin.extension.view.ViewExtension;

import java.util.Locale;

public class PluginImpl implements Plugin, ViewExtension {

    private View view;

    public static void main(String[] args) {
        // just for testing...
        ApplicationStarter starter = new ApplicationStarter();
        starter.run(args, new PluginImpl());
    }

    @Override
    public View getView() {
        return view;
    }

    @Override
    public void init(Locale arg0) {
        view = new PluginView();
    }

    @Override
    public void shutdown() {
    }

    @Override
    public void switchLocale(Locale arg0) {
    }
}
