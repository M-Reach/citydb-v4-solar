package gui;

import org.citydb.api.plugin.extension.view.View;

import javax.swing.*;
import java.awt.*;

public class PluginView extends View {

    // Private members ----------------------------------------------------------
    private PanelMain panelMain;

    // Constructor --------------------------------------------------------------
    public PluginView() {

        panelMain = new PanelMain();

        //
        // // Init Panels
        // ------------------------------------------------------------
        // // Create all panels of the gui and set their relations
        // //
        // -------------------------------------------------------------------------
        // panelsimpar = new PanelSimPar();
        // panelexdev = new PanelExDev();
        // panelsim = new PanelSimulation();
        //
        // // Dependency SubPanel SimPar <-> ExDev
        // panelsimpar.setPanelexdev( panelexdev );
        // panelexdev.setPanelsimpar( panelsimpar );
        //
        // // Dependency SubPanel PanelCurrent <-> PanelExDev
        // panelsim.setPanelexdev( panelexdev );
        // panelexdev.setPanelcurrent( panelsim );
        //
        // // Dependency SubPanel PanelCurrent <-> PanelSimPar
        // panelsim.setPanelsimpar( panelsimpar );
        // panelsimpar.setPanelcurrent( panelsim );
        //
        // // Create PanelHead
        // panelhead = new PanelHead();
        //
        // // Set Dependency PanelHead -> SubPanel
        // panelhead.setPanelsimpar( panelsimpar );
        // panelhead.setPanelExDEv( panelexdev );
        // panelhead.setPanelcurrent( panelsim );
        //
        // // Init Controllers
        // -------------------------------------------------------
        // // Set Dependency Controller -> SubPanels
        // exdevcontroller = new ExDevController( panelexdev );
        // simparcontroller = new SimParController( panelsimpar );
        // simcon = new SimulationController();
        //
        // // Set depndency panelcurrent -> simulationcontroller
        // panelsim.setSimcon( simcon );

    }

    // Plugin API methods -------------------------------------------------------
    @Override
    public Icon getIcon() {
        return null;
    }

    @Override
    public String getLocalizedTitle() {
        return "Sun Potential Analyst";
    }

    @Override
    public String getToolTip() {
        return null;
    }

    @Override
    public Component getViewComponent() {
        return panelMain;
    }
}
