package gui;

import config.ShadowingFeature;
import config.ShadowingFeatureType;
import config.SunpotConfig;
import db.DBController;
import gui.custom.CompTitledPane;
import gui.filter.MyDblFilter;
import gui.filter.MyIntFilter;
import io.out.pointresults.PointResultExporter;
import org.citydb.api.concurrent.PoolSizeAdaptationStrategy;
import org.citydb.api.event.Event;
import org.citydb.api.event.EventHandler;
import org.citydb.api.event.global.GlobalEvents;
import org.citydb.api.gui.ComponentFactory;
import org.citydb.api.registry.ObjectRegistry;
import texture.TextureCLI;
import util.log.SunPotLogger;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelMain extends JPanel implements EventHandler {

    /*
     * // Double Filter for textFieldX PlainDocument doc_x = (PlainDocument)
     * textFieldX.getDocument(); doc_x.setDocumentFilter( new MyDblFilter() ); (
     * (AbstractDocument) textFieldStepDays.getDocument() ) .setDocumentFilter(
     * new MyIntFilter() );
     */

    // private attributes
    // -------------------------------------------------------
    private ComponentFactory guiFactory = ObjectRegistry.getInstance()
      .getViewController().getComponentFactory();

    JPanel panelAreaSelection = new JPanel();

    private JCheckBox chckbxBuildings;
    private JCheckBox chckbxBuildinginstallations;
    private JCheckBox checkBoxLeapYear;
    private JCheckBox chckbxStoreTriangles;
    private JCheckBox chckbxWallSurfaces;
    private JCheckBox chckbxRoofSurfaces;
    private JCheckBox chckbxLoD2BldgMultisurface;
    private JCheckBox chckbxLoD2SolitaryVegetationObject;

    private JComboBox<Object> comboBoxPoolSize;

    private JTextField textFieldTileLength;
    private JTextField textFieldTileCount;
    private GridBagConstraints gbc_panelAreaSelection;
    private JTextField textFieldYear;
    private JTextField textFieldStepDays;
    private JTextField textFieldStepHours;
    private JTextField textFieldStepAzimut;
    private JTextField textFieldStepZenit;
    private JTextField textFieldAngleOffset;
    private JTextField textFieldPointDistance;
    private JTextField textFieldPointOffset;
    private JTextField textFieldSunPointsCount;
    private JTextField textFieldAvailableCPUs;
    private JTextField textFieldPointDistanceSun;
    private JTextField textFieldSRID;
    private JTextField textFieldLAT;
    private JTextField textFieldLON;
    private JTextField textFieldTimeZone;
    private JTextField textFieldPointDistanceHemisphere;
    private JTextField textFieldMaxDepth;
    private JTextField textFieldMaxElements;
    private JTextField textFieldInitTrams;
    private JTextField textFieldTolerance;
    private JTextField textFieldConfigFilePath;

    private final SunPotLogger spl = SunPotLogger.getInstance();
    private JTextField textFieldHost;
    private JTextField textFieldPort;
    private JTextField textFieldDbname;
    private JTextField textFieldUsername;
    private JTextField textFieldMaxThreads;
    private JTextField textFieldCoreThreads;
    private JTextField textFieldQueueSize;

    private JCheckBox chckbxTIN;
    private DefaultListModel<String> GMLIDModel = new DefaultListModel<>();
    private JList<String> listGMLIDList;
    private JButton btnAdd;
    private JButton btnRemove;
    private BasicArrowButton btnDown;
    private BasicArrowButton btnUp;
    private JCheckBox chckbxShowPassword;
    private JPasswordField passwordField;
    private JButton btnExportPointCloud;
    private JButton btnExpPointCloudSelectPath;
    private JTextField textFieldExpPointCloudPath;
    private JCheckBox chckbxYearlyAggregated;
    private JCheckBox chckbxMonthlyAggregated;
    private JCheckBox chckbxFullPointResult;
    private String csvExportPath;

    private JComboBox<Object> comboBoxTexture;
    private JCheckBox chckbxTextureOverwriteExisting;
    private JCheckBox chckbxTextureYearly;
    private JRadioButton rdbtnTextureAuto;
    private JRadioButton rdbtnTextureManual;
    ButtonGroup radioTextureGroup = new ButtonGroup();
    private JTextField textFieldTextureLower;
    private JTextField textFieldTextureUpper;
    private JCheckBox chckbxTextureMonthly;
    private JCheckBox chckbxTextureJan;
    private JCheckBox chckbxTextureFeb;
    private JCheckBox chckbxTextureMar;
    private JCheckBox chckbxTextureApr;
    private JCheckBox chckbxTextureMay;
    private JCheckBox chckbxTextureJun;
    private JCheckBox chckbxTextureJul;
    private JCheckBox chckbxTextureAug;
    private JCheckBox chckbxTextureSep;
    private JCheckBox chckbxTextureOct;
    private JCheckBox chckbxTextureNov;
    private JCheckBox chckbxTextureDec;
    private JButton btnTextureCalc;
    private JPanel panelPointCloud;
    private JLabel lblLowerB;
    private JLabel lblUpperB;
    private JPanel panelTexture;

    /**
     * Create the panel.
     */
    public PanelMain() {

        // register for conn state event
        ObjectRegistry.getInstance().getEventDispatcher()
          .addEventHandler(GlobalEvents.DATABASE_CONNECTION_STATE, this);
        this.setMinimumSize(new Dimension(800, 800));

        GridBagLayout gridBagLayout = new GridBagLayout();
        gridBagLayout.columnWidths = new int[]{80, 50, 50, 0};
        gridBagLayout.rowHeights = new int[]{0, 0, 0, 169, 0, 0, 0};
        gridBagLayout.columnWeights = new double[]{1.0, 3.0, 1.0,
          Double.MIN_VALUE};
        gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 1.0,
          Double.MIN_VALUE};
        setLayout(gridBagLayout);

        panelAreaSelection = guiFactory.createBoundingBoxPanel();
        gbc_panelAreaSelection = new GridBagConstraints();
        gbc_panelAreaSelection.gridwidth = 2;
        gbc_panelAreaSelection.insets = new Insets(0, 0, 5, 0);
        gbc_panelAreaSelection.fill = GridBagConstraints.BOTH;
        gbc_panelAreaSelection.gridx = 0;
        gbc_panelAreaSelection.gridy = 0;
        panelAreaSelection.setBorder(new TitledBorder(null, "Simulation area",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));

        GridBagConstraints gbc_panelAreaSelection = new GridBagConstraints();
        gbc_panelAreaSelection.gridwidth = 2;
        gbc_panelAreaSelection.insets = new Insets(0, 0, 5, 0);
        gbc_panelAreaSelection.fill = GridBagConstraints.BOTH;
        gbc_panelAreaSelection.gridx = 0;
        gbc_panelAreaSelection.gridy = 0;
        panelAreaSelection.setBorder(new TitledBorder(null, "Simulation area",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));

        JPanel panelShadingFeat = new JPanel();
        panelShadingFeat.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Shadowing Features",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagConstraints gbc_panelShadingFeat = new GridBagConstraints();
        gbc_panelShadingFeat.gridwidth = 2;
        gbc_panelShadingFeat.insets = new Insets(0, 0, 5, 5);
        gbc_panelShadingFeat.fill = GridBagConstraints.BOTH;
        gbc_panelShadingFeat.gridx = 0;
        gbc_panelShadingFeat.gridy = 0;
        add(panelShadingFeat, gbc_panelShadingFeat);
        GridBagLayout gbl_panelShadingFeat = new GridBagLayout();
        gbl_panelShadingFeat.columnWidths = new int[]{0, 0, 30, 30, 30, 30, 30,
          30, 0};
        gbl_panelShadingFeat.rowHeights = new int[]{0, 0, 0, 0, 36};
        gbl_panelShadingFeat.columnWeights = new double[]{0.0, 0.0, 1.0, 0.0, 0.0,
          0.0, 0.0, 0.0, Double.MIN_VALUE};
        gbl_panelShadingFeat.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0};
        panelShadingFeat.setLayout(gbl_panelShadingFeat);

        chckbxBuildings = new JCheckBox("Buildings");
        GridBagConstraints gbc_chckbxBuildings = new GridBagConstraints();
        gbc_chckbxBuildings.anchor = GridBagConstraints.WEST;
        gbc_chckbxBuildings.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxBuildings.gridx = 0;
        gbc_chckbxBuildings.gridy = 0;
        panelShadingFeat.add(chckbxBuildings, gbc_chckbxBuildings);
        chckbxBuildings.setSelected(true);

        chckbxTIN = new JCheckBox("Terrain");
        // chckbxTIN.setSelected( true );
        final CompTitledPane p1 = new CompTitledPane(chckbxTIN);
        p1.getContentPane().setBounds(6, 27, 192, 127);
        chckbxTIN.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                p1.setEnabled(e.getStateChange() == ItemEvent.SELECTED);
                enableGMLIDInput();
            }
        });

        GridBagConstraints gbc_panel_1_1_1 = new GridBagConstraints();
        gbc_panel_1_1_1.gridwidth = 6;
        gbc_panel_1_1_1.gridheight = 5;
        gbc_panel_1_1_1.fill = GridBagConstraints.BOTH;
        gbc_panel_1_1_1.gridx = 2;
        gbc_panel_1_1_1.gridy = 0;
        panelShadingFeat.add(p1, gbc_panel_1_1_1);
        GridBagLayout gridBagLayout_1 = new GridBagLayout();
        gridBagLayout_1.columnWidths = new int[]{0, 0, 0};
        gridBagLayout_1.rowHeights = new int[]{0, 0, 0, 0};
        gridBagLayout_1.columnWeights = new double[]{0.1, 0.1, 100.0};
        gridBagLayout_1.rowWeights = new double[]{1.0, 1.0, 0.0,
          Double.MIN_VALUE};
        p1.getContentPane().setLayout(gridBagLayout_1);

        btnAdd = new JButton("Add");
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                String newGMLID = JOptionPane.showInputDialog(
                  ObjectRegistry.getInstance().getViewController().getTopFrame(),
                  "Add new GML-ID:", "", JOptionPane.PLAIN_MESSAGE);
                if (newGMLID != null && newGMLID.length() > 0) {
                    int selectedIndex = listGMLIDList.getSelectedIndex();
                    if (selectedIndex >= 0) {
                        GMLIDModel.insertElementAt(newGMLID, selectedIndex + 1);
                        listGMLIDList.setSelectedIndex(selectedIndex + 1);
                        listGMLIDList.ensureIndexIsVisible(selectedIndex + 1);
                    } else {
                        GMLIDModel.insertElementAt(newGMLID, GMLIDModel.size());
                        listGMLIDList.setSelectedIndex(GMLIDModel.size() - 1);
                        listGMLIDList.ensureIndexIsVisible(GMLIDModel.size() - 1);
                    }
                    spl.info("Added GMLID " + newGMLID + ".");
                }
            }
        });
        GridBagConstraints gbc_btnAdd = new GridBagConstraints();
        gbc_btnAdd.fill = GridBagConstraints.HORIZONTAL;
        gbc_btnAdd.gridwidth = 2;
        gbc_btnAdd.anchor = GridBagConstraints.SOUTH;
        gbc_btnAdd.insets = new Insets(0, 0, 5, 5);
        gbc_btnAdd.gridx = 0;
        gbc_btnAdd.gridy = 0;
        p1.getContentPane().add(btnAdd, gbc_btnAdd);

        JScrollPane scrollPane = new JScrollPane();
        GridBagConstraints gbc_scrollPane = new GridBagConstraints();
        gbc_scrollPane.gridheight = 3;
        gbc_scrollPane.fill = GridBagConstraints.BOTH;
        gbc_scrollPane.gridx = 2;
        gbc_scrollPane.gridy = 0;
        p1.getContentPane().add(scrollPane, gbc_scrollPane);

        listGMLIDList = new JList<String>();
        listGMLIDList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane.setViewportView(listGMLIDList);
        listGMLIDList.setValueIsAdjusting(true);
        listGMLIDList
          .setBorder(new LineBorder(SystemColor.activeCaptionBorder));

        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf47");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf48");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf49");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf50");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf51");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf52");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf53");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf54");
        GMLIDModel.addElement("DieErsteGMLID_29x84v7n98fh4710dfg2adr89fsf55");
        listGMLIDList.setModel(GMLIDModel);

        btnRemove = new JButton("Remove");
        btnRemove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = listGMLIDList.getSelectedIndex();
                if (selectedIndex >= 0) {
                    spl.info("Removed GMLID " + GMLIDModel.get(selectedIndex) + ".");
                    GMLIDModel.remove(selectedIndex);
                    if (selectedIndex < GMLIDModel.size()) {
                        listGMLIDList.setSelectedIndex(selectedIndex);
                    } else {
                        listGMLIDList.setSelectedIndex(selectedIndex - 1);
                    }
                }
            }
        });

        btnDown = new BasicArrowButton(BasicArrowButton.SOUTH);
        btnDown.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = listGMLIDList.getSelectedIndex();
                listGMLIDList.setSelectedIndex(selectedIndex + 1);
                listGMLIDList.ensureIndexIsVisible(listGMLIDList.getSelectedIndex());
            }
        });
        GridBagConstraints gbc_btnDown = new GridBagConstraints();
        gbc_btnDown.fill = GridBagConstraints.BOTH;
        gbc_btnDown.insets = new Insets(0, 0, 5, 5);
        gbc_btnDown.gridx = 0;
        gbc_btnDown.gridy = 1;
        p1.getContentPane().add(btnDown, gbc_btnDown);

        btnUp = new BasicArrowButton(BasicArrowButton.NORTH);
        GridBagConstraints gbc_btnUp = new GridBagConstraints();
        gbc_btnUp.fill = GridBagConstraints.BOTH;
        gbc_btnUp.insets = new Insets(0, 0, 5, 5);
        gbc_btnUp.gridx = 1;
        gbc_btnUp.gridy = 1;
        p1.getContentPane().add(btnUp, gbc_btnUp);
        btnUp.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedIndex = listGMLIDList.getSelectedIndex();
                if (selectedIndex >= 0) {
                    listGMLIDList.setSelectedIndex(selectedIndex - 1);
                } else if (selectedIndex == -1) {
                    listGMLIDList.setSelectedIndex(GMLIDModel.size() - 1);
                }
                listGMLIDList.ensureIndexIsVisible(listGMLIDList.getSelectedIndex());
            }
        });
        GridBagConstraints gbc_btnRemove = new GridBagConstraints();
        gbc_btnRemove.fill = GridBagConstraints.HORIZONTAL;
        gbc_btnRemove.gridwidth = 2;
        gbc_btnRemove.insets = new Insets(0, 0, 0, 5);
        gbc_btnRemove.gridx = 0;
        gbc_btnRemove.gridy = 2;
        p1.getContentPane().add(btnRemove, gbc_btnRemove);

        chckbxBuildinginstallations = new JCheckBox("BuildingInstallations");
        GridBagConstraints gbc_chckbxBuildinginstallations = new GridBagConstraints();
        gbc_chckbxBuildinginstallations.anchor = GridBagConstraints.WEST;
        gbc_chckbxBuildinginstallations.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxBuildinginstallations.gridx = 0;
        gbc_chckbxBuildinginstallations.gridy = 1;
        panelShadingFeat.add(chckbxBuildinginstallations,
          gbc_chckbxBuildinginstallations);

        chckbxLoD2BldgMultisurface = new JCheckBox("Multi-Surface");
        GridBagConstraints gbc_chckbxLoD2BldgMultisurface = new GridBagConstraints();
        gbc_chckbxLoD2BldgMultisurface.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxLoD2BldgMultisurface.anchor = GridBagConstraints.WEST;
        gbc_chckbxLoD2BldgMultisurface.gridx = 0;
        gbc_chckbxLoD2BldgMultisurface.gridy = 2;
        panelShadingFeat.add(chckbxLoD2BldgMultisurface,
          gbc_chckbxLoD2BldgMultisurface);

        chckbxLoD2SolitaryVegetationObject = new JCheckBox("Vegetation");
        GridBagConstraints gbc_chckbxLoD2SolitaryVegetationObject = new GridBagConstraints();
        gbc_chckbxLoD2SolitaryVegetationObject.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxLoD2SolitaryVegetationObject.anchor = GridBagConstraints.WEST;
        gbc_chckbxLoD2SolitaryVegetationObject.gridx = 0;
        gbc_chckbxLoD2SolitaryVegetationObject.gridy = 3;
        panelShadingFeat.add(chckbxLoD2SolitaryVegetationObject,
          gbc_chckbxLoD2SolitaryVegetationObject);

        JPanel panel_2 = new JPanel();
        panel_2.setBorder(new TitledBorder(null, "Database Settings",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagConstraints gbc_panel_2 = new GridBagConstraints();
        gbc_panel_2.insets = new Insets(0, 0, 5, 0);
        gbc_panel_2.fill = GridBagConstraints.BOTH;
        gbc_panel_2.gridx = 2;
        gbc_panel_2.gridy = 0;
        add(panel_2, gbc_panel_2);
        GridBagLayout gbl_panel_2 = new GridBagLayout();
        gbl_panel_2.columnWidths = new int[]{0, 0, 0};
        gbl_panel_2.rowHeights = new int[]{0, 0, 0, 0, 0, 0};
        gbl_panel_2.columnWeights = new double[]{0.0, 1.0, Double.MIN_VALUE};
        gbl_panel_2.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
        panel_2.setLayout(gbl_panel_2);

        JLabel lblServer = new JLabel("Server");
        GridBagConstraints gbc_lblServer = new GridBagConstraints();
        gbc_lblServer.insets = new Insets(0, 0, 5, 5);
        gbc_lblServer.anchor = GridBagConstraints.EAST;
        gbc_lblServer.gridx = 0;
        gbc_lblServer.gridy = 0;
        panel_2.add(lblServer, gbc_lblServer);

        textFieldHost = new JTextField();
        GridBagConstraints gbc_textFieldServer = new GridBagConstraints();
        gbc_textFieldServer.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldServer.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldServer.gridx = 1;
        gbc_textFieldServer.gridy = 0;
        panel_2.add(textFieldHost, gbc_textFieldServer);
        textFieldHost.setColumns(10);

        JLabel lblPort = new JLabel("Port");
        GridBagConstraints gbc_lblPort = new GridBagConstraints();
        gbc_lblPort.anchor = GridBagConstraints.EAST;
        gbc_lblPort.insets = new Insets(0, 0, 5, 5);
        gbc_lblPort.gridx = 0;
        gbc_lblPort.gridy = 1;
        panel_2.add(lblPort, gbc_lblPort);

        textFieldPort = new JTextField();
        GridBagConstraints gbc_textFieldPort = new GridBagConstraints();
        gbc_textFieldPort.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldPort.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldPort.gridx = 1;
        gbc_textFieldPort.gridy = 1;
        panel_2.add(textFieldPort, gbc_textFieldPort);
        textFieldPort.setColumns(10);
        ((AbstractDocument) textFieldPort.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblDatabase = new JLabel("Database");
        GridBagConstraints gbc_lblDatabase = new GridBagConstraints();
        gbc_lblDatabase.anchor = GridBagConstraints.EAST;
        gbc_lblDatabase.insets = new Insets(0, 0, 5, 5);
        gbc_lblDatabase.gridx = 0;
        gbc_lblDatabase.gridy = 2;
        panel_2.add(lblDatabase, gbc_lblDatabase);

        textFieldDbname = new JTextField();
        GridBagConstraints gbc_textFieldDatabase = new GridBagConstraints();
        gbc_textFieldDatabase.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldDatabase.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldDatabase.gridx = 1;
        gbc_textFieldDatabase.gridy = 2;
        panel_2.add(textFieldDbname, gbc_textFieldDatabase);
        textFieldDbname.setColumns(10);

        JLabel lblUsername = new JLabel("Username");
        GridBagConstraints gbc_lblUsername = new GridBagConstraints();
        gbc_lblUsername.anchor = GridBagConstraints.EAST;
        gbc_lblUsername.insets = new Insets(0, 0, 5, 5);
        gbc_lblUsername.gridx = 0;
        gbc_lblUsername.gridy = 3;
        panel_2.add(lblUsername, gbc_lblUsername);

        textFieldUsername = new JTextField();
        GridBagConstraints gbc_textFieldUsername = new GridBagConstraints();
        gbc_textFieldUsername.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldUsername.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldUsername.gridx = 1;
        gbc_textFieldUsername.gridy = 3;
        panel_2.add(textFieldUsername, gbc_textFieldUsername);
        textFieldUsername.setColumns(10);

        JLabel lblPassword = new JLabel("Password");
        GridBagConstraints gbc_lblPassword = new GridBagConstraints();
        gbc_lblPassword.anchor = GridBagConstraints.EAST;
        gbc_lblPassword.insets = new Insets(0, 0, 5, 5);
        gbc_lblPassword.gridx = 0;
        gbc_lblPassword.gridy = 4;
        panel_2.add(lblPassword, gbc_lblPassword);

        passwordField = new JPasswordField();
        GridBagConstraints gbc_passwordField = new GridBagConstraints();
        gbc_passwordField.insets = new Insets(0, 0, 5, 0);
        gbc_passwordField.fill = GridBagConstraints.HORIZONTAL;
        gbc_passwordField.gridx = 1;
        gbc_passwordField.gridy = 4;
        panel_2.add(passwordField, gbc_passwordField);

        chckbxShowPassword = new JCheckBox("Show password");
        chckbxShowPassword.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (chckbxShowPassword.isSelected()) {
                    passwordField.setEchoChar((char) 0);
                } else {
                    passwordField.setEchoChar('\u25CF');
                }
            }
        });
        GridBagConstraints gbc_chckbxShowPassword = new GridBagConstraints();
        gbc_chckbxShowPassword.anchor = GridBagConstraints.WEST;
        gbc_chckbxShowPassword.gridwidth = 2;
        gbc_chckbxShowPassword.gridx = 0;
        gbc_chckbxShowPassword.gridy = 5;
        panel_2.add(chckbxShowPassword, gbc_chckbxShowPassword);

        JPanel panelSettings = new JPanel();
        panelSettings.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Settings",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagConstraints gbc_panelSettings = new GridBagConstraints();
        gbc_panelSettings.insets = new Insets(0, 0, 5, 0);
        gbc_panelSettings.anchor = GridBagConstraints.NORTH;
        gbc_panelSettings.gridwidth = 3;
        gbc_panelSettings.fill = GridBagConstraints.HORIZONTAL;
        gbc_panelSettings.gridx = 0;
        gbc_panelSettings.gridy = 1;
        add(panelSettings, gbc_panelSettings);
        GridBagLayout gbl_panelSettings = new GridBagLayout();
        gbl_panelSettings.columnWidths = new int[]{246, 234, 237, 0};
        gbl_panelSettings.rowHeights = new int[]{0, 0, 0, 0};
        gbl_panelSettings.columnWeights = new double[]{1.0, 1.0, 1.0,
          Double.MIN_VALUE};
        gbl_panelSettings.rowWeights = new double[]{1.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelSettings.setLayout(gbl_panelSettings);

        JPanel panelSun = new JPanel();
        panelSun.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Sun points",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagConstraints gbc_panelSun = new GridBagConstraints();
        gbc_panelSun.gridheight = 2;
        gbc_panelSun.fill = GridBagConstraints.BOTH;
        gbc_panelSun.insets = new Insets(0, 0, 5, 5);
        gbc_panelSun.gridx = 0;
        gbc_panelSun.gridy = 0;
        panelSettings.add(panelSun, gbc_panelSun);
        GridBagLayout gbl_panelSun = new GridBagLayout();
        gbl_panelSun.columnWidths = new int[]{0, 50, 0};
        gbl_panelSun.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0};
        gbl_panelSun.columnWeights = new double[]{0.0, 1.0, Double.MIN_VALUE};
        gbl_panelSun.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelSun.setLayout(gbl_panelSun);

        JLabel lblYear = new JLabel("Year");
        GridBagConstraints gbc_lblYear = new GridBagConstraints();
        gbc_lblYear.anchor = GridBagConstraints.EAST;
        gbc_lblYear.insets = new Insets(0, 0, 5, 5);
        gbc_lblYear.gridx = 0;
        gbc_lblYear.gridy = 0;
        panelSun.add(lblYear, gbc_lblYear);

        textFieldYear = new JTextField();
        textFieldYear.setText("2015");
        GridBagConstraints gbc_textFieldYear = new GridBagConstraints();
        gbc_textFieldYear.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldYear.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldYear.gridx = 1;
        gbc_textFieldYear.gridy = 0;
        panelSun.add(textFieldYear, gbc_textFieldYear);
        textFieldYear.setColumns(10);
        ((AbstractDocument) textFieldYear.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel labelStepDays = new JLabel("Step days");
        GridBagConstraints gbc_labelStepDays = new GridBagConstraints();
        gbc_labelStepDays.anchor = GridBagConstraints.EAST;
        gbc_labelStepDays.insets = new Insets(0, 0, 5, 5);
        gbc_labelStepDays.gridx = 0;
        gbc_labelStepDays.gridy = 1;
        panelSun.add(labelStepDays, gbc_labelStepDays);

        textFieldStepDays = new JTextField();
        textFieldStepDays.setText("1");
        GridBagConstraints gbc_textFieldStepDays = new GridBagConstraints();
        gbc_textFieldStepDays.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldStepDays.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldStepDays.gridx = 1;
        gbc_textFieldStepDays.gridy = 1;
        panelSun.add(textFieldStepDays, gbc_textFieldStepDays);
        textFieldStepDays.setColumns(10);
        ((AbstractDocument) textFieldStepDays.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblStepHours = new JLabel("Step hours");
        GridBagConstraints gbc_lblStepHours = new GridBagConstraints();
        gbc_lblStepHours.anchor = GridBagConstraints.EAST;
        gbc_lblStepHours.insets = new Insets(0, 0, 5, 5);
        gbc_lblStepHours.gridx = 0;
        gbc_lblStepHours.gridy = 2;
        panelSun.add(lblStepHours, gbc_lblStepHours);

        textFieldStepHours = new JTextField();
        textFieldStepHours.setText("1");
        GridBagConstraints gbc_textFieldStepHours = new GridBagConstraints();
        gbc_textFieldStepHours.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldStepHours.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldStepHours.gridx = 1;
        gbc_textFieldStepHours.gridy = 2;
        panelSun.add(textFieldStepHours, gbc_textFieldStepHours);
        textFieldStepHours.setColumns(10);
        ((AbstractDocument) textFieldStepHours.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblPointDistanceSun = new JLabel("Point distance [m]");
        GridBagConstraints gbc_lblPointDistanceSun = new GridBagConstraints();
        gbc_lblPointDistanceSun.anchor = GridBagConstraints.EAST;
        gbc_lblPointDistanceSun.insets = new Insets(0, 0, 5, 5);
        gbc_lblPointDistanceSun.gridx = 0;
        gbc_lblPointDistanceSun.gridy = 3;
        panelSun.add(lblPointDistanceSun, gbc_lblPointDistanceSun);

        textFieldPointDistanceSun = new JTextField();
        textFieldPointDistanceSun.setText("100000000.0");
        GridBagConstraints gbc_textFieldPointDistanceSun = new GridBagConstraints();
        gbc_textFieldPointDistanceSun.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldPointDistanceSun.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldPointDistanceSun.gridx = 1;
        gbc_textFieldPointDistanceSun.gridy = 3;
        panelSun.add(textFieldPointDistanceSun, gbc_textFieldPointDistanceSun);
        textFieldPointDistanceSun.setColumns(10);
        ((AbstractDocument) textFieldPointDistanceSun.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblSunPointCount = new JLabel("Count");
        GridBagConstraints gbc_lblSunPointCount = new GridBagConstraints();
        gbc_lblSunPointCount.anchor = GridBagConstraints.EAST;
        gbc_lblSunPointCount.insets = new Insets(0, 0, 5, 5);
        gbc_lblSunPointCount.gridx = 0;
        gbc_lblSunPointCount.gridy = 4;
        panelSun.add(lblSunPointCount, gbc_lblSunPointCount);

        textFieldSunPointsCount = new JTextField();
        textFieldSunPointsCount.setEditable(false);
        textFieldSunPointsCount.setHorizontalAlignment(SwingConstants.CENTER);
        textFieldSunPointsCount.setText("8760");
        GridBagConstraints gbc_textFieldSunPointsCount = new GridBagConstraints();
        gbc_textFieldSunPointsCount.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldSunPointsCount.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldSunPointsCount.gridx = 1;
        gbc_textFieldSunPointsCount.gridy = 4;
        panelSun.add(textFieldSunPointsCount, gbc_textFieldSunPointsCount);
        textFieldSunPointsCount.setColumns(10);
        ((AbstractDocument) textFieldSunPointsCount.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblLeapYear = new JLabel("Leap year");
        GridBagConstraints gbc_lblLeapYear = new GridBagConstraints();
        gbc_lblLeapYear.anchor = GridBagConstraints.EAST;
        gbc_lblLeapYear.insets = new Insets(0, 0, 0, 5);
        gbc_lblLeapYear.gridx = 0;
        gbc_lblLeapYear.gridy = 5;
        panelSun.add(lblLeapYear, gbc_lblLeapYear);

        checkBoxLeapYear = new JCheckBox("");
        GridBagConstraints gbc_checkBoxLeapYear = new GridBagConstraints();
        gbc_checkBoxLeapYear.gridx = 1;
        gbc_checkBoxLeapYear.gridy = 5;
        panelSun.add(checkBoxLeapYear, gbc_checkBoxLeapYear);

        JPanel panelHemisphere = new JPanel();
        GridBagConstraints gbc_panelHemisphere = new GridBagConstraints();
        gbc_panelHemisphere.fill = GridBagConstraints.BOTH;
        gbc_panelHemisphere.insets = new Insets(0, 0, 5, 5);
        gbc_panelHemisphere.gridx = 1;
        gbc_panelHemisphere.gridy = 0;
        panelSettings.add(panelHemisphere, gbc_panelHemisphere);
        panelHemisphere.setBorder(new TitledBorder(null, "Hemisphere",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagLayout gbl_panelHemisphere = new GridBagLayout();
        gbl_panelHemisphere.columnWidths = new int[]{0, 50, 0};
        gbl_panelHemisphere.rowHeights = new int[]{0, 0, 0, 0, 0};
        gbl_panelHemisphere.columnWeights = new double[]{0.0, 1.0,
          Double.MIN_VALUE};
        gbl_panelHemisphere.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelHemisphere.setLayout(gbl_panelHemisphere);

        JLabel lblStepAzimut = new JLabel("Step azimut [rad]");
        GridBagConstraints gbc_lblStepAzimut = new GridBagConstraints();
        gbc_lblStepAzimut.anchor = GridBagConstraints.EAST;
        gbc_lblStepAzimut.insets = new Insets(0, 0, 5, 5);
        gbc_lblStepAzimut.gridx = 0;
        gbc_lblStepAzimut.gridy = 0;
        panelHemisphere.add(lblStepAzimut, gbc_lblStepAzimut);

        textFieldStepAzimut = new JTextField();
        textFieldStepAzimut.setText("0.17");
        GridBagConstraints gbc_textFieldStepAzimut = new GridBagConstraints();
        gbc_textFieldStepAzimut.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldStepAzimut.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldStepAzimut.gridx = 1;
        gbc_textFieldStepAzimut.gridy = 0;
        panelHemisphere.add(textFieldStepAzimut, gbc_textFieldStepAzimut);
        textFieldStepAzimut.setColumns(10);
        ((AbstractDocument) textFieldStepAzimut.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblStepZenit = new JLabel("Step zenit [rad]");
        GridBagConstraints gbc_lblStepZenit = new GridBagConstraints();
        gbc_lblStepZenit.anchor = GridBagConstraints.EAST;
        gbc_lblStepZenit.insets = new Insets(0, 0, 5, 5);
        gbc_lblStepZenit.gridx = 0;
        gbc_lblStepZenit.gridy = 1;
        panelHemisphere.add(lblStepZenit, gbc_lblStepZenit);

        textFieldStepZenit = new JTextField();
        textFieldStepZenit.setText("0.23");
        GridBagConstraints gbc_textFieldStepZenit = new GridBagConstraints();
        gbc_textFieldStepZenit.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldStepZenit.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldStepZenit.gridx = 1;
        gbc_textFieldStepZenit.gridy = 1;
        panelHemisphere.add(textFieldStepZenit, gbc_textFieldStepZenit);
        textFieldStepZenit.setColumns(10);
        ((AbstractDocument) textFieldStepZenit.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblOffset = new JLabel("Offset [rad]");
        GridBagConstraints gbc_lblOffset = new GridBagConstraints();
        gbc_lblOffset.insets = new Insets(0, 0, 5, 5);
        gbc_lblOffset.anchor = GridBagConstraints.EAST;
        gbc_lblOffset.gridx = 0;
        gbc_lblOffset.gridy = 2;
        panelHemisphere.add(lblOffset, gbc_lblOffset);

        textFieldAngleOffset = new JTextField();
        textFieldAngleOffset.setText("0.12");
        GridBagConstraints gbc_textField = new GridBagConstraints();
        gbc_textField.insets = new Insets(0, 0, 5, 0);
        gbc_textField.fill = GridBagConstraints.HORIZONTAL;
        gbc_textField.gridx = 1;
        gbc_textField.gridy = 2;
        panelHemisphere.add(textFieldAngleOffset, gbc_textField);
        textFieldAngleOffset.setColumns(10);
        ((AbstractDocument) textFieldAngleOffset.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblPointDistanceHemisphere = new JLabel("Point distance [m]");
        GridBagConstraints gbc_lblPointDistanceHemisphere = new GridBagConstraints();
        gbc_lblPointDistanceHemisphere.anchor = GridBagConstraints.EAST;
        gbc_lblPointDistanceHemisphere.insets = new Insets(0, 0, 0, 5);
        gbc_lblPointDistanceHemisphere.gridx = 0;
        gbc_lblPointDistanceHemisphere.gridy = 3;
        panelHemisphere.add(lblPointDistanceHemisphere,
          gbc_lblPointDistanceHemisphere);

        textFieldPointDistanceHemisphere = new JTextField();
        textFieldPointDistanceHemisphere.setText("100000000.0");
        GridBagConstraints gbc_textFieldPointDistanceHemisphere = new GridBagConstraints();
        gbc_textFieldPointDistanceHemisphere.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldPointDistanceHemisphere.gridx = 1;
        gbc_textFieldPointDistanceHemisphere.gridy = 3;
        panelHemisphere.add(textFieldPointDistanceHemisphere,
          gbc_textFieldPointDistanceHemisphere);
        textFieldPointDistanceHemisphere.setColumns(10);
        ((AbstractDocument) textFieldPointDistanceHemisphere.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JPanel panelLocation = new JPanel();
        GridBagConstraints gbc_panelLocation = new GridBagConstraints();
        gbc_panelLocation.fill = GridBagConstraints.BOTH;
        gbc_panelLocation.insets = new Insets(0, 0, 5, 0);
        gbc_panelLocation.gridx = 2;
        gbc_panelLocation.gridy = 0;
        panelSettings.add(panelLocation, gbc_panelLocation);
        panelLocation.setBorder(new TitledBorder(null, "Location",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagLayout gbl_panelLocation = new GridBagLayout();
        gbl_panelLocation.columnWidths = new int[]{0, 0, 0};
        gbl_panelLocation.rowHeights = new int[]{0, 0, 0, 0, 0};
        gbl_panelLocation.columnWeights = new double[]{0.0, 1.0,
          Double.MIN_VALUE};
        gbl_panelLocation.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelLocation.setLayout(gbl_panelLocation);

        JLabel lblNewLabel = new JLabel("SRID");
        GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
        gbc_lblNewLabel.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabel.gridx = 0;
        gbc_lblNewLabel.gridy = 0;
        panelLocation.add(lblNewLabel, gbc_lblNewLabel);

        textFieldSRID = new JTextField();
        textFieldSRID.setText("31468");
        GridBagConstraints gbc_textFieldSRID = new GridBagConstraints();
        gbc_textFieldSRID.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldSRID.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldSRID.gridx = 1;
        gbc_textFieldSRID.gridy = 0;
        panelLocation.add(textFieldSRID, gbc_textFieldSRID);
        textFieldSRID.setColumns(10);
        ((AbstractDocument) textFieldSRID.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblLat = new JLabel("LAT");
        GridBagConstraints gbc_lblLat = new GridBagConstraints();
        gbc_lblLat.anchor = GridBagConstraints.EAST;
        gbc_lblLat.insets = new Insets(0, 0, 5, 5);
        gbc_lblLat.gridx = 0;
        gbc_lblLat.gridy = 1;
        panelLocation.add(lblLat, gbc_lblLat);

        textFieldLAT = new JTextField();
        GridBagConstraints gbc_textFieldLAT = new GridBagConstraints();
        gbc_textFieldLAT.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldLAT.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldLAT.gridx = 1;
        gbc_textFieldLAT.gridy = 1;
        panelLocation.add(textFieldLAT, gbc_textFieldLAT);
        textFieldLAT.setColumns(10);
        ((AbstractDocument) textFieldLAT.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblLon = new JLabel("LON");
        GridBagConstraints gbc_lblLon = new GridBagConstraints();
        gbc_lblLon.anchor = GridBagConstraints.EAST;
        gbc_lblLon.insets = new Insets(0, 0, 5, 5);
        gbc_lblLon.gridx = 0;
        gbc_lblLon.gridy = 2;
        panelLocation.add(lblLon, gbc_lblLon);

        textFieldLON = new JTextField();
        GridBagConstraints gbc_textFieldLON = new GridBagConstraints();
        gbc_textFieldLON.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldLON.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldLON.gridx = 1;
        gbc_textFieldLON.gridy = 2;
        panelLocation.add(textFieldLON, gbc_textFieldLON);
        textFieldLON.setColumns(10);
        ((AbstractDocument) textFieldLON.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblTimezone = new JLabel("TimeZone");
        GridBagConstraints gbc_lblTimezone = new GridBagConstraints();
        gbc_lblTimezone.anchor = GridBagConstraints.EAST;
        gbc_lblTimezone.insets = new Insets(0, 0, 0, 5);
        gbc_lblTimezone.gridx = 0;
        gbc_lblTimezone.gridy = 3;
        panelLocation.add(lblTimezone, gbc_lblTimezone);

        textFieldTimeZone = new JTextField();
        GridBagConstraints gbc_textFieldTimeZone = new GridBagConstraints();
        gbc_textFieldTimeZone.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldTimeZone.gridx = 1;
        gbc_textFieldTimeZone.gridy = 3;
        panelLocation.add(textFieldTimeZone, gbc_textFieldTimeZone);
        textFieldTimeZone.setColumns(10);
        ((AbstractDocument) textFieldTimeZone.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JPanel panelIndex = new JPanel();
        GridBagConstraints gbc_panelIndex = new GridBagConstraints();
        gbc_panelIndex.fill = GridBagConstraints.BOTH;
        gbc_panelIndex.insets = new Insets(0, 0, 5, 5);
        gbc_panelIndex.gridx = 1;
        gbc_panelIndex.gridy = 1;
        panelSettings.add(panelIndex, gbc_panelIndex);
        panelIndex.setBorder(new TitledBorder(null, "Index", TitledBorder.LEADING,
          TitledBorder.TOP, null, null));
        GridBagLayout gbl_panelIndex = new GridBagLayout();
        gbl_panelIndex.columnWidths = new int[]{0, 0, 0};
        gbl_panelIndex.rowHeights = new int[]{0, 0, 0};
        gbl_panelIndex.columnWeights = new double[]{0.0, 1.0, Double.MIN_VALUE};
        gbl_panelIndex.rowWeights = new double[]{0.0, 0.0, Double.MIN_VALUE};
        panelIndex.setLayout(gbl_panelIndex);

        JLabel lblMaxDepth = new JLabel("Max. depth");
        GridBagConstraints gbc_lblMaxDepth = new GridBagConstraints();
        gbc_lblMaxDepth.anchor = GridBagConstraints.EAST;
        gbc_lblMaxDepth.insets = new Insets(0, 0, 5, 5);
        gbc_lblMaxDepth.gridx = 0;
        gbc_lblMaxDepth.gridy = 0;
        panelIndex.add(lblMaxDepth, gbc_lblMaxDepth);

        textFieldMaxDepth = new JTextField();
        textFieldMaxDepth.setText("5");
        GridBagConstraints gbc_textFieldMaxDepth = new GridBagConstraints();
        gbc_textFieldMaxDepth.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldMaxDepth.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldMaxDepth.gridx = 1;
        gbc_textFieldMaxDepth.gridy = 0;
        panelIndex.add(textFieldMaxDepth, gbc_textFieldMaxDepth);
        textFieldMaxDepth.setColumns(10);
        ((AbstractDocument) textFieldMaxDepth.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblMaxElements = new JLabel("Max. elements");
        GridBagConstraints gbc_lblMaxElements = new GridBagConstraints();
        gbc_lblMaxElements.anchor = GridBagConstraints.EAST;
        gbc_lblMaxElements.insets = new Insets(0, 0, 0, 5);
        gbc_lblMaxElements.gridx = 0;
        gbc_lblMaxElements.gridy = 1;
        panelIndex.add(lblMaxElements, gbc_lblMaxElements);

        textFieldMaxElements = new JTextField();
        textFieldMaxElements.setText("10");
        GridBagConstraints gbc_textFieldMaxElements = new GridBagConstraints();
        gbc_textFieldMaxElements.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldMaxElements.gridx = 1;
        gbc_textFieldMaxElements.gridy = 1;
        panelIndex.add(textFieldMaxElements, gbc_textFieldMaxElements);
        textFieldMaxElements.setColumns(10);
        ((AbstractDocument) textFieldMaxElements.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JPanel panelPointGrid = new JPanel();
        panelPointGrid.setBorder(new TitledBorder(null, "Point grid",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagConstraints gbc_panelPointGrid = new GridBagConstraints();
        gbc_panelPointGrid.fill = GridBagConstraints.HORIZONTAL;
        gbc_panelPointGrid.insets = new Insets(0, 0, 5, 0);
        gbc_panelPointGrid.anchor = GridBagConstraints.NORTH;
        gbc_panelPointGrid.gridx = 2;
        gbc_panelPointGrid.gridy = 1;
        panelSettings.add(panelPointGrid, gbc_panelPointGrid);
        GridBagLayout gbl_panelPointGrid = new GridBagLayout();
        gbl_panelPointGrid.columnWidths = new int[]{0, 50, 0};
        gbl_panelPointGrid.rowHeights = new int[]{0, 0, 0};
        gbl_panelPointGrid.columnWeights = new double[]{0.0, 1.0,
          Double.MIN_VALUE};
        gbl_panelPointGrid.rowWeights = new double[]{0.0, 0.0, Double.MIN_VALUE};
        panelPointGrid.setLayout(gbl_panelPointGrid);

        JLabel lblPointDistanceGrid = new JLabel("Point distance [m]");
        lblPointDistanceGrid
          .setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        GridBagConstraints gbc_lblPointDistanceGrid = new GridBagConstraints();
        gbc_lblPointDistanceGrid.anchor = GridBagConstraints.EAST;
        gbc_lblPointDistanceGrid.insets = new Insets(0, 0, 5, 5);
        gbc_lblPointDistanceGrid.gridx = 0;
        gbc_lblPointDistanceGrid.gridy = 0;
        panelPointGrid.add(lblPointDistanceGrid, gbc_lblPointDistanceGrid);

        textFieldPointDistance = new JTextField();
        textFieldPointDistance.setText("2");
        GridBagConstraints gbc_textFieldPointDistance = new GridBagConstraints();
        gbc_textFieldPointDistance.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldPointDistance.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldPointDistance.gridx = 1;
        gbc_textFieldPointDistance.gridy = 0;
        panelPointGrid.add(textFieldPointDistance, gbc_textFieldPointDistance);
        textFieldPointDistance.setColumns(10);
        ((AbstractDocument) textFieldPointDistance.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblPointOffsetm = new JLabel("Point offset [m]");
        GridBagConstraints gbc_lblPointOffsetm = new GridBagConstraints();
        gbc_lblPointOffsetm.anchor = GridBagConstraints.EAST;
        gbc_lblPointOffsetm.insets = new Insets(0, 0, 0, 5);
        gbc_lblPointOffsetm.gridx = 0;
        gbc_lblPointOffsetm.gridy = 1;
        panelPointGrid.add(lblPointOffsetm, gbc_lblPointOffsetm);

        textFieldPointOffset = new JTextField();
        textFieldPointOffset.setText("0.15");
        GridBagConstraints gbc_textFieldPointOffset = new GridBagConstraints();
        gbc_textFieldPointOffset.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldPointOffset.gridx = 1;
        gbc_textFieldPointOffset.gridy = 1;
        panelPointGrid.add(textFieldPointOffset, gbc_textFieldPointOffset);
        textFieldPointOffset.setColumns(10);
        ((AbstractDocument) textFieldPointOffset.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JPanel panelTiling = new JPanel();
        GridBagConstraints gbc_panelTiling = new GridBagConstraints();
        gbc_panelTiling.insets = new Insets(0, 0, 0, 5);
        gbc_panelTiling.fill = GridBagConstraints.BOTH;
        gbc_panelTiling.gridx = 0;
        gbc_panelTiling.gridy = 2;
        panelSettings.add(panelTiling, gbc_panelTiling);
        panelTiling.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Tiling",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagLayout gbl_panelTiling = new GridBagLayout();
        gbl_panelTiling.columnWidths = new int[]{0, 0};
        gbl_panelTiling.rowHeights = new int[]{0, 0};
        gbl_panelTiling.columnWeights = new double[]{0.0, 0.0};
        gbl_panelTiling.rowWeights = new double[]{0.0, 0.0};
        panelTiling.setLayout(gbl_panelTiling);

        JLabel lblLength = new JLabel("length [m]");
        GridBagConstraints gbc_lblLength = new GridBagConstraints();
        gbc_lblLength.anchor = GridBagConstraints.WEST;
        gbc_lblLength.insets = new Insets(0, 0, 5, 5);
        gbc_lblLength.gridx = 0;
        gbc_lblLength.gridy = 0;
        panelTiling.add(lblLength, gbc_lblLength);

        textFieldTileLength = new JTextField();
        GridBagConstraints gbc_textFieldTileLength = new GridBagConstraints();
        gbc_textFieldTileLength.insets = new Insets(0, 0, 5, 5);
        gbc_textFieldTileLength.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldTileLength.gridx = 1;
        gbc_textFieldTileLength.gridy = 0;
        panelTiling.add(textFieldTileLength, gbc_textFieldTileLength);
        textFieldTileLength.setColumns(10);
        ((AbstractDocument) textFieldTileLength.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblCount = new JLabel("Count");
        GridBagConstraints gbc_lblCount = new GridBagConstraints();
        gbc_lblCount.anchor = GridBagConstraints.EAST;
        gbc_lblCount.insets = new Insets(0, 0, 0, 5);
        gbc_lblCount.gridx = 0;
        gbc_lblCount.gridy = 1;
        panelTiling.add(lblCount, gbc_lblCount);

        textFieldTileCount = new JTextField();
        textFieldTileCount.setHorizontalAlignment(SwingConstants.CENTER);
        textFieldTileCount.setText("1");
        textFieldTileCount.setEditable(false);
        GridBagConstraints gbc_textFieldTileCount = new GridBagConstraints();
        gbc_textFieldTileCount.insets = new Insets(0, 0, 0, 5);
        gbc_textFieldTileCount.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldTileCount.gridx = 1;
        gbc_textFieldTileCount.gridy = 1;
        panelTiling.add(textFieldTileCount, gbc_textFieldTileCount);
        textFieldTileCount.setColumns(10);
        ((AbstractDocument) textFieldTileCount.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JPanel panel = new JPanel();
        GridBagConstraints gbc_panel = new GridBagConstraints();
        gbc_panel.fill = GridBagConstraints.BOTH;
        gbc_panel.insets = new Insets(0, 0, 0, 5);
        gbc_panel.gridx = 1;
        gbc_panel.gridy = 2;
        panelSettings.add(panel, gbc_panel);
        panel.setBorder(new TitledBorder(null, "NASA calibration",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagLayout gbl_panel = new GridBagLayout();
        gbl_panel.columnWidths = new int[]{0, 0, 0};
        gbl_panel.rowHeights = new int[]{0, 0, 0};
        gbl_panel.columnWeights = new double[]{0.0, 1.0, Double.MIN_VALUE};
        gbl_panel.rowWeights = new double[]{0.0, 0.0, Double.MIN_VALUE};
        panel.setLayout(gbl_panel);

        JLabel lblInitialTransmissivity = new JLabel("Initial Transmissivity");
        GridBagConstraints gbc_lblInitialTransmissivity = new GridBagConstraints();
        gbc_lblInitialTransmissivity.insets = new Insets(0, 0, 5, 5);
        gbc_lblInitialTransmissivity.anchor = GridBagConstraints.EAST;
        gbc_lblInitialTransmissivity.gridx = 0;
        gbc_lblInitialTransmissivity.gridy = 0;
        panel.add(lblInitialTransmissivity, gbc_lblInitialTransmissivity);

        textFieldInitTrams = new JTextField();
        GridBagConstraints gbc_textFieldInitTrams = new GridBagConstraints();
        gbc_textFieldInitTrams.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldInitTrams.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldInitTrams.gridx = 1;
        gbc_textFieldInitTrams.gridy = 0;
        panel.add(textFieldInitTrams, gbc_textFieldInitTrams);
        textFieldInitTrams.setColumns(10);
        ((AbstractDocument) textFieldInitTrams.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JLabel lblTolerance = new JLabel("Tolerance [%]");
        GridBagConstraints gbc_lblTolerance = new GridBagConstraints();
        gbc_lblTolerance.anchor = GridBagConstraints.EAST;
        gbc_lblTolerance.insets = new Insets(0, 0, 0, 5);
        gbc_lblTolerance.gridx = 0;
        gbc_lblTolerance.gridy = 1;
        panel.add(lblTolerance, gbc_lblTolerance);

        textFieldTolerance = new JTextField();
        GridBagConstraints gbc_textFieldTolerance = new GridBagConstraints();
        gbc_textFieldTolerance.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldTolerance.gridx = 1;
        gbc_textFieldTolerance.gridy = 1;
        panel.add(textFieldTolerance, gbc_textFieldTolerance);
        textFieldTolerance.setColumns(10);
        ((AbstractDocument) textFieldTolerance.getDocument())
          .setDocumentFilter(new MyDblFilter());

        JPanel Simulate = new JPanel();
        GridBagConstraints gbc_Simulate = new GridBagConstraints();
        gbc_Simulate.fill = GridBagConstraints.BOTH;
        gbc_Simulate.gridx = 2;
        gbc_Simulate.gridy = 2;
        panelSettings.add(Simulate, gbc_Simulate);
        Simulate.setBorder(new TitledBorder(null, "Simulate",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagLayout gbl_Simulate = new GridBagLayout();
        gbl_Simulate.columnWidths = new int[]{0};
        gbl_Simulate.rowHeights = new int[]{0, 0};
        gbl_Simulate.columnWeights = new double[]{1.0};
        gbl_Simulate.rowWeights = new double[]{0.0, 0.0};
        Simulate.setLayout(gbl_Simulate);

        chckbxWallSurfaces = new JCheckBox("Wall surfaces");
        GridBagConstraints gbc_chckbxWallSurfaces = new GridBagConstraints();
        gbc_chckbxWallSurfaces.anchor = GridBagConstraints.WEST;
        gbc_chckbxWallSurfaces.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxWallSurfaces.gridx = 0;
        gbc_chckbxWallSurfaces.gridy = 0;
        Simulate.add(chckbxWallSurfaces, gbc_chckbxWallSurfaces);

        chckbxRoofSurfaces = new JCheckBox("Roof surfaces");
        GridBagConstraints gbc_chckbxRoofSurfaces = new GridBagConstraints();
        gbc_chckbxRoofSurfaces.insets = new Insets(0, 0, 0, 5);
        gbc_chckbxRoofSurfaces.anchor = GridBagConstraints.WEST;
        gbc_chckbxRoofSurfaces.gridx = 0;
        gbc_chckbxRoofSurfaces.gridy = 1;
        Simulate.add(chckbxRoofSurfaces, gbc_chckbxRoofSurfaces);

        JPanel panelPerformance = new JPanel();
        GridBagConstraints gbc_panelPerformance = new GridBagConstraints();
        gbc_panelPerformance.anchor = GridBagConstraints.NORTH;
        gbc_panelPerformance.fill = GridBagConstraints.HORIZONTAL;
        gbc_panelPerformance.insets = new Insets(0, 0, 5, 5);
        gbc_panelPerformance.gridx = 0;
        gbc_panelPerformance.gridy = 2;
        add(panelPerformance, gbc_panelPerformance);
        panelPerformance.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Multi Threading",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagLayout gbl_panelPerformance = new GridBagLayout();
        gbl_panelPerformance.columnWidths = new int[]{0, 50, 0};
        gbl_panelPerformance.rowHeights = new int[]{0, 0, 0, 0, 0, 0};
        gbl_panelPerformance.columnWeights = new double[]{0.0, 1.0,
          Double.MIN_VALUE};
        gbl_panelPerformance.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelPerformance.setLayout(gbl_panelPerformance);

        JLabel lblAvailableCpus = new JLabel("Available CPUs");
        GridBagConstraints gbc_lblAvailableCpus = new GridBagConstraints();
        gbc_lblAvailableCpus.anchor = GridBagConstraints.EAST;
        gbc_lblAvailableCpus.insets = new Insets(0, 0, 5, 5);
        gbc_lblAvailableCpus.gridx = 0;
        gbc_lblAvailableCpus.gridy = 0;
        panelPerformance.add(lblAvailableCpus, gbc_lblAvailableCpus);

        textFieldAvailableCPUs = new JTextField();
        textFieldAvailableCPUs.setHorizontalAlignment(SwingConstants.CENTER);
        textFieldAvailableCPUs.setEditable(false);
        textFieldAvailableCPUs.setText("8");
        GridBagConstraints gbc_textFieldAvailableCPUs = new GridBagConstraints();
        gbc_textFieldAvailableCPUs.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldAvailableCPUs.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldAvailableCPUs.gridx = 1;
        gbc_textFieldAvailableCPUs.gridy = 0;
        panelPerformance.add(textFieldAvailableCPUs, gbc_textFieldAvailableCPUs);
        textFieldAvailableCPUs.setColumns(10);

        JLabel lblMaxThreads = new JLabel("Max. threads");
        GridBagConstraints gbc_lblMaxThreads = new GridBagConstraints();
        gbc_lblMaxThreads.anchor = GridBagConstraints.EAST;
        gbc_lblMaxThreads.insets = new Insets(0, 0, 5, 5);
        gbc_lblMaxThreads.gridx = 0;
        gbc_lblMaxThreads.gridy = 1;
        panelPerformance.add(lblMaxThreads, gbc_lblMaxThreads);

        textFieldMaxThreads = new JTextField();
        GridBagConstraints gbc_textFieldMaxThreads = new GridBagConstraints();
        gbc_textFieldMaxThreads.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldMaxThreads.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldMaxThreads.gridx = 1;
        gbc_textFieldMaxThreads.gridy = 1;
        panelPerformance.add(textFieldMaxThreads, gbc_textFieldMaxThreads);
        textFieldMaxThreads.setColumns(10);
        ((AbstractDocument) textFieldMaxThreads.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblCoreThreads = new JLabel("Core threads");
        GridBagConstraints gbc_lblCoreThreads = new GridBagConstraints();
        gbc_lblCoreThreads.anchor = GridBagConstraints.EAST;
        gbc_lblCoreThreads.insets = new Insets(0, 0, 5, 5);
        gbc_lblCoreThreads.gridx = 0;
        gbc_lblCoreThreads.gridy = 2;
        panelPerformance.add(lblCoreThreads, gbc_lblCoreThreads);

        textFieldCoreThreads = new JTextField();
        GridBagConstraints gbc_textFieldCoreThreads = new GridBagConstraints();
        gbc_textFieldCoreThreads.insets = new Insets(0, 0, 5, 0);
        gbc_textFieldCoreThreads.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldCoreThreads.gridx = 1;
        gbc_textFieldCoreThreads.gridy = 2;
        panelPerformance.add(textFieldCoreThreads, gbc_textFieldCoreThreads);
        textFieldCoreThreads.setColumns(10);
        ((AbstractDocument) textFieldCoreThreads.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JLabel lblPoolSizeAdaptionStrategy = new JLabel(
          "Pool size adaption strategy");
        GridBagConstraints gbc_lblPoolSizeAdaptionStrategy = new GridBagConstraints();
        gbc_lblPoolSizeAdaptionStrategy.anchor = GridBagConstraints.EAST;
        gbc_lblPoolSizeAdaptionStrategy.insets = new Insets(0, 0, 5, 5);
        gbc_lblPoolSizeAdaptionStrategy.gridx = 0;
        gbc_lblPoolSizeAdaptionStrategy.gridy = 3;
        panelPerformance.add(lblPoolSizeAdaptionStrategy,
          gbc_lblPoolSizeAdaptionStrategy);

        comboBoxPoolSize = new JComboBox<Object>(
          PoolSizeAdaptationStrategy.values());
        GridBagConstraints gbc_comboBoxPoolSize = new GridBagConstraints();
        gbc_comboBoxPoolSize.insets = new Insets(0, 0, 5, 0);
        gbc_comboBoxPoolSize.fill = GridBagConstraints.HORIZONTAL;
        gbc_comboBoxPoolSize.gridx = 1;
        gbc_comboBoxPoolSize.gridy = 3;
        panelPerformance.add(comboBoxPoolSize, gbc_comboBoxPoolSize);

        JLabel lblQueueSize = new JLabel("Queue size");
        GridBagConstraints gbc_lblQueueSize = new GridBagConstraints();
        gbc_lblQueueSize.anchor = GridBagConstraints.EAST;
        gbc_lblQueueSize.insets = new Insets(0, 0, 0, 5);
        gbc_lblQueueSize.gridx = 0;
        gbc_lblQueueSize.gridy = 4;
        panelPerformance.add(lblQueueSize, gbc_lblQueueSize);

        textFieldQueueSize = new JTextField();
        GridBagConstraints gbc_textFieldQueueSize = new GridBagConstraints();
        gbc_textFieldQueueSize.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldQueueSize.gridx = 1;
        gbc_textFieldQueueSize.gridy = 4;
        panelPerformance.add(textFieldQueueSize, gbc_textFieldQueueSize);
        textFieldQueueSize.setColumns(10);
        ((AbstractDocument) textFieldAvailableCPUs.getDocument())
          .setDocumentFilter(new MyIntFilter());
        ((AbstractDocument) textFieldQueueSize.getDocument())
          .setDocumentFilter(new MyIntFilter());

        JPanel panelConfigFile = new JPanel();
        panelConfigFile.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Configuration Manager",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagConstraints gbc_panelConfigFile = new GridBagConstraints();
        gbc_panelConfigFile.insets = new Insets(0, 0, 5, 5);
        gbc_panelConfigFile.fill = GridBagConstraints.BOTH;
        gbc_panelConfigFile.gridx = 1;
        gbc_panelConfigFile.gridy = 2;
        add(panelConfigFile, gbc_panelConfigFile);
        GridBagLayout gbl_panelConfigFile = new GridBagLayout();
        gbl_panelConfigFile.columnWidths = new int[]{0, 0, 0};
        gbl_panelConfigFile.rowHeights = new int[]{0, 0, 0, 0, 0};
        gbl_panelConfigFile.columnWeights = new double[]{1.0, 0.0,
          Double.MIN_VALUE};
        gbl_panelConfigFile.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelConfigFile.setLayout(gbl_panelConfigFile);

        JButton btnDefaultConfig = new JButton("Default");
        btnDefaultConfig.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                int defaultRep = JOptionPane.showConfirmDialog(
                  ObjectRegistry.getInstance().getViewController().getTopFrame(),
                  "Do you really want to reset the config to default?",
                  "Sunpot Config", JOptionPane.YES_NO_OPTION);
                if (defaultRep == JOptionPane.YES_OPTION) {
                    setValues(new SunpotConfig().getDefaultConfig(true));
                    chckbxShowPassword.setSelected(false);
                    passwordField.setEchoChar('\u25CF');
                    textFieldConfigFilePath.setText("default config");
                    spl.info("Default config loaded.");
                }
            }
        });

        JButton btnOpenConfigFile = new JButton("Open");
        btnOpenConfigFile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadConfig();
            }
        });

        JButton btnSaveConfigAs = new JButton("Save As");
        btnSaveConfigAs.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SunpotConfig sunpotConfig = readGUI();

                File saveFile = openFileChooserSaveXML();
                if (saveFile != null) {
                    sunpotConfig.marshal(saveFile);
                    spl.info(
                      "Success saving config file to " + saveFile.getAbsolutePath());
                }
            }
        });

        GridBagConstraints gbc_btnSaveConfigAs = new GridBagConstraints();
        gbc_btnSaveConfigAs.insets = new Insets(0, 0, 5, 0);
        gbc_btnSaveConfigAs.fill = GridBagConstraints.HORIZONTAL;
        gbc_btnSaveConfigAs.gridx = 1;
        gbc_btnSaveConfigAs.gridy = 0;
        panelConfigFile.add(btnSaveConfigAs, gbc_btnSaveConfigAs);
        GridBagConstraints gbc_btnOpenConfigFile = new GridBagConstraints();
        gbc_btnOpenConfigFile.fill = GridBagConstraints.HORIZONTAL;
        gbc_btnOpenConfigFile.insets = new Insets(0, 0, 5, 0);
        gbc_btnOpenConfigFile.gridx = 1;
        gbc_btnOpenConfigFile.gridy = 1;
        panelConfigFile.add(btnOpenConfigFile, gbc_btnOpenConfigFile);
        GridBagConstraints gbc_btnDefaultConfig = new GridBagConstraints();
        gbc_btnDefaultConfig.insets = new Insets(0, 0, 5, 0);
        gbc_btnDefaultConfig.fill = GridBagConstraints.HORIZONTAL;
        gbc_btnDefaultConfig.gridx = 1;
        gbc_btnDefaultConfig.gridy = 2;
        panelConfigFile.add(btnDefaultConfig, gbc_btnDefaultConfig);

        textFieldConfigFilePath = new JTextField();
        textFieldConfigFilePath.setText("/c/config.xml");
        GridBagConstraints gbc_txtConfigFilePath = new GridBagConstraints();
        gbc_txtConfigFilePath.gridwidth = 2;
        gbc_txtConfigFilePath.fill = GridBagConstraints.HORIZONTAL;
        gbc_txtConfigFilePath.gridx = 0;
        gbc_txtConfigFilePath.gridy = 3;
        panelConfigFile.add(textFieldConfigFilePath, gbc_txtConfigFilePath);
        textFieldConfigFilePath.setColumns(10);
        textFieldConfigFilePath.setEditable(false);

        JPanel panelDebug = new JPanel();
        GridBagConstraints gbc_panelDebug = new GridBagConstraints();
        gbc_panelDebug.insets = new Insets(0, 0, 5, 0);
        gbc_panelDebug.fill = GridBagConstraints.BOTH;
        gbc_panelDebug.gridx = 2;
        gbc_panelDebug.gridy = 2;
        add(panelDebug, gbc_panelDebug);
        panelDebug.setBorder(new TitledBorder(null, "Debug", TitledBorder.LEADING,
          TitledBorder.TOP, null, null));
        GridBagLayout gbl_panelDebug = new GridBagLayout();
        gbl_panelDebug.columnWidths = new int[]{0, 0, 0, 0, 0};
        gbl_panelDebug.rowHeights = new int[]{0, 0};
        gbl_panelDebug.columnWeights = new double[]{0.0, 0.0, 1.0, 0.0,
          Double.MIN_VALUE};
        gbl_panelDebug.rowWeights = new double[]{0.0, Double.MIN_VALUE};
        panelDebug.setLayout(gbl_panelDebug);

        chckbxStoreTriangles = new JCheckBox("store Triangles");
        GridBagConstraints gbc_chckbxStoreTriangles = new GridBagConstraints();
        gbc_chckbxStoreTriangles.insets = new Insets(0, 0, 0, 5);
        gbc_chckbxStoreTriangles.gridx = 0;
        gbc_chckbxStoreTriangles.gridy = 0;
        panelDebug.add(chckbxStoreTriangles, gbc_chckbxStoreTriangles);

        JButton btnStartSimulation = new JButton("Start simulation");
        btnStartSimulation.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            }
        });

        panelPointCloud = new JPanel();
        GridBagConstraints gbc_panelPointCloud = new GridBagConstraints();
        gbc_panelPointCloud.anchor = GridBagConstraints.NORTH;
        gbc_panelPointCloud.fill = GridBagConstraints.HORIZONTAL;
        gbc_panelPointCloud.insets = new Insets(0, 0, 5, 5);
        gbc_panelPointCloud.gridx = 0;
        gbc_panelPointCloud.gridy = 3;
        add(panelPointCloud, gbc_panelPointCloud);
        panelPointCloud.setBorder(new TitledBorder(
          UIManager.getBorder("TitledBorder.border"), "Export point cloud",
          TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
        GridBagLayout gbl_panelPointCloud = new GridBagLayout();
        gbl_panelPointCloud.columnWidths = new int[]{0, 0, 0};
        gbl_panelPointCloud.rowHeights = new int[]{0, 0, 0, 0, 0, 0};
        gbl_panelPointCloud.columnWeights = new double[]{1.0, 0.0,
          Double.MIN_VALUE};
        gbl_panelPointCloud.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0,
          Double.MIN_VALUE};
        panelPointCloud.setLayout(gbl_panelPointCloud);

        chckbxYearlyAggregated = new JCheckBox("Yearly aggregated");
        chckbxYearlyAggregated.setEnabled(false);
        GridBagConstraints gbc_chckbxYearlyAggregated = new GridBagConstraints();
        gbc_chckbxYearlyAggregated.anchor = GridBagConstraints.WEST;
        gbc_chckbxYearlyAggregated.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxYearlyAggregated.gridx = 0;
        gbc_chckbxYearlyAggregated.gridy = 0;
        panelPointCloud.add(chckbxYearlyAggregated, gbc_chckbxYearlyAggregated);

        btnExportPointCloud = new JButton("Export");
        btnExportPointCloud.setEnabled(false);
        btnExportPointCloud.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                exportCSV(csvExportPath);
            }
        });
        GridBagConstraints gbc_btnExportPointCloud = new GridBagConstraints();
        gbc_btnExportPointCloud.fill = GridBagConstraints.BOTH;
        gbc_btnExportPointCloud.gridheight = 3;
        gbc_btnExportPointCloud.insets = new Insets(0, 0, 5, 0);
        gbc_btnExportPointCloud.gridx = 1;
        gbc_btnExportPointCloud.gridy = 0;
        panelPointCloud.add(btnExportPointCloud, gbc_btnExportPointCloud);

        chckbxMonthlyAggregated = new JCheckBox("Monthly aggregated");
        chckbxMonthlyAggregated.setEnabled(false);
        GridBagConstraints gbc_chckbxMonthlyAggregated = new GridBagConstraints();
        gbc_chckbxMonthlyAggregated.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxMonthlyAggregated.anchor = GridBagConstraints.WEST;
        gbc_chckbxMonthlyAggregated.gridx = 0;
        gbc_chckbxMonthlyAggregated.gridy = 1;
        panelPointCloud.add(chckbxMonthlyAggregated, gbc_chckbxMonthlyAggregated);

        chckbxFullPointResult = new JCheckBox("Full point result table");
        chckbxFullPointResult.setEnabled(false);
        GridBagConstraints gbc_chckbxFullPointResult = new GridBagConstraints();
        gbc_chckbxFullPointResult.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxFullPointResult.anchor = GridBagConstraints.WEST;
        gbc_chckbxFullPointResult.gridx = 0;
        gbc_chckbxFullPointResult.gridy = 2;
        panelPointCloud.add(chckbxFullPointResult, gbc_chckbxFullPointResult);

        textFieldExpPointCloudPath = new JTextField();
        textFieldExpPointCloudPath.setEnabled(false);
        textFieldExpPointCloudPath.setEditable(false);
        textFieldExpPointCloudPath.setText("select folder first");
        GridBagConstraints gbc_txtExpPointCloudPath = new GridBagConstraints();
        gbc_txtExpPointCloudPath.gridwidth = 2;
        gbc_txtExpPointCloudPath.fill = GridBagConstraints.HORIZONTAL;
        gbc_txtExpPointCloudPath.insets = new Insets(0, 0, 5, 5);
        gbc_txtExpPointCloudPath.gridx = 0;
        gbc_txtExpPointCloudPath.gridy = 3;
        panelPointCloud.add(textFieldExpPointCloudPath, gbc_txtExpPointCloudPath);
        textFieldExpPointCloudPath.setColumns(10);

        btnExpPointCloudSelectPath = new JButton("Choose");
        btnExpPointCloudSelectPath.setEnabled(false);
        btnExpPointCloudSelectPath.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                File csvFile = openFileChooserSaveCSV();
                if (csvFile != null) {
                    textFieldExpPointCloudPath.setText(csvFile.getAbsolutePath());
                    csvExportPath = csvFile.getAbsolutePath();
                    btnExportPointCloud.setEnabled(true);
                }
            }
        });
        GridBagConstraints gbc_btnExppointcloudselectpath = new GridBagConstraints();
        gbc_btnExppointcloudselectpath.gridx = 1;
        gbc_btnExppointcloudselectpath.gridy = 4;
        panelPointCloud.add(btnExpPointCloudSelectPath,
          gbc_btnExppointcloudselectpath);

        panelTexture = new JPanel();
        panelTexture.setBorder(new TitledBorder(null, "Texture generation",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagConstraints gbc_panelTexture = new GridBagConstraints();
        gbc_panelTexture.anchor = GridBagConstraints.NORTH;
        gbc_panelTexture.insets = new Insets(0, 0, 5, 5);
        gbc_panelTexture.fill = GridBagConstraints.HORIZONTAL;
        gbc_panelTexture.gridx = 1;
        gbc_panelTexture.gridy = 3;
        add(panelTexture, gbc_panelTexture);
        GridBagLayout gbl_panelTexture = new GridBagLayout();
        gbl_panelTexture.columnWidths = new int[]{140, 0, 0};
        gbl_panelTexture.rowHeights = new int[]{0, 0, 0, 40, 0, 30, 0};
        gbl_panelTexture.columnWeights = new double[]{0.0, 1.0, 0.1};
        gbl_panelTexture.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 0.0,
          0.0};
        panelTexture.setLayout(gbl_panelTexture);

        String[] comboStr = {"Global rad"};
        comboBoxTexture = new JComboBox<Object>(comboStr);
        comboBoxTexture.setEnabled(false);
        GridBagConstraints gbc_comboBoxTexture = new GridBagConstraints();
        gbc_comboBoxTexture.fill = GridBagConstraints.HORIZONTAL;
        gbc_comboBoxTexture.insets = new Insets(0, 0, 5, 5);
        gbc_comboBoxTexture.gridx = 0;
        gbc_comboBoxTexture.gridy = 0;
        panelTexture.add(comboBoxTexture, gbc_comboBoxTexture);

        chckbxTextureMonthly = new JCheckBox("Monthly");
        final CompTitledPane p2 = new CompTitledPane(chckbxTextureMonthly);
        p2.getTitleComponent().setEnabled(false);
        p2.getContentPane().setBounds(6, 27, 202, 99);
        chckbxTextureMonthly.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                p2.setEnabled(e.getStateChange() == ItemEvent.SELECTED);
                enableTextureMonths();
            }
        });

        GridBagConstraints gbc_panel_3 = new GridBagConstraints();
        gbc_panel_3.gridwidth = 2;
        gbc_panel_3.insets = new Insets(0, 0, 5, 0);
        gbc_panel_3.gridheight = 5;
        gbc_panel_3.fill = GridBagConstraints.BOTH;
        gbc_panel_3.gridx = 1;
        gbc_panel_3.gridy = 0;
        panelTexture.add(p2, gbc_panel_3);
        GridBagLayout gbl_panel_3 = new GridBagLayout();
        gbl_panel_3.columnWidths = new int[]{0, 0, 0, 0};
        gbl_panel_3.rowHeights = new int[]{0, 0, 0};
        gbl_panel_3.columnWeights = new double[]{1.0, 1.0, 1.0, 1.0};
        gbl_panel_3.rowWeights = new double[]{0.0, 0.0, 0.0};
        p2.getContentPane().setLayout(gbl_panel_3);

        chckbxTextureJan = new JCheckBox("Jan");
        chckbxTextureJan.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureJan = new GridBagConstraints();
        gbc_chckbxTextureJan.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureJan.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureJan.gridx = 0;
        gbc_chckbxTextureJan.gridy = 0;
        p2.getContentPane().add(chckbxTextureJan, gbc_chckbxTextureJan);

        chckbxTextureApr = new JCheckBox("Apr");
        chckbxTextureApr.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureApr = new GridBagConstraints();
        gbc_chckbxTextureApr.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureApr.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureApr.gridx = 1;
        gbc_chckbxTextureApr.gridy = 0;
        p2.getContentPane().add(chckbxTextureApr, gbc_chckbxTextureApr);

        chckbxTextureJul = new JCheckBox("Jul");
        chckbxTextureJul.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureJul = new GridBagConstraints();
        gbc_chckbxTextureJul.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureJul.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureJul.gridx = 2;
        gbc_chckbxTextureJul.gridy = 0;
        p2.getContentPane().add(chckbxTextureJul, gbc_chckbxTextureJul);

        chckbxTextureOct = new JCheckBox("Oct");
        chckbxTextureOct.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureOct = new GridBagConstraints();
        gbc_chckbxTextureOct.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureOct.insets = new Insets(0, 0, 5, 0);
        gbc_chckbxTextureOct.gridx = 3;
        gbc_chckbxTextureOct.gridy = 0;
        p2.getContentPane().add(chckbxTextureOct, gbc_chckbxTextureOct);

        chckbxTextureFeb = new JCheckBox("Feb");
        chckbxTextureFeb.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureFeb = new GridBagConstraints();
        gbc_chckbxTextureFeb.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureFeb.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureFeb.gridx = 0;
        gbc_chckbxTextureFeb.gridy = 1;
        p2.getContentPane().add(chckbxTextureFeb, gbc_chckbxTextureFeb);

        chckbxTextureMay = new JCheckBox("May");
        chckbxTextureMay.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureMay = new GridBagConstraints();
        gbc_chckbxTextureMay.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureMay.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureMay.gridx = 1;
        gbc_chckbxTextureMay.gridy = 1;
        p2.getContentPane().add(chckbxTextureMay, gbc_chckbxTextureMay);

        chckbxTextureAug = new JCheckBox("Aug");
        chckbxTextureAug.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureAug = new GridBagConstraints();
        gbc_chckbxTextureAug.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureAug.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureAug.gridx = 2;
        gbc_chckbxTextureAug.gridy = 1;
        p2.getContentPane().add(chckbxTextureAug, gbc_chckbxTextureAug);

        chckbxTextureNov = new JCheckBox("Nov");
        chckbxTextureNov.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureNov = new GridBagConstraints();
        gbc_chckbxTextureNov.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureNov.insets = new Insets(0, 0, 5, 0);
        gbc_chckbxTextureNov.gridx = 3;
        gbc_chckbxTextureNov.gridy = 1;
        p2.getContentPane().add(chckbxTextureNov, gbc_chckbxTextureNov);

        chckbxTextureMar = new JCheckBox("Mar");
        chckbxTextureMar.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureMar = new GridBagConstraints();
        gbc_chckbxTextureMar.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureMar.insets = new Insets(0, 0, 0, 5);
        gbc_chckbxTextureMar.gridx = 0;
        gbc_chckbxTextureMar.gridy = 2;
        p2.getContentPane().add(chckbxTextureMar, gbc_chckbxTextureMar);

        chckbxTextureJun = new JCheckBox("Jun");
        chckbxTextureJun.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureJun = new GridBagConstraints();
        gbc_chckbxTextureJun.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureJun.insets = new Insets(0, 0, 0, 5);
        gbc_chckbxTextureJun.gridx = 1;
        gbc_chckbxTextureJun.gridy = 2;
        p2.getContentPane().add(chckbxTextureJun, gbc_chckbxTextureJun);

        chckbxTextureSep = new JCheckBox("Sep");
        chckbxTextureSep.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureSep = new GridBagConstraints();
        gbc_chckbxTextureSep.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureSep.insets = new Insets(0, 0, 0, 5);
        gbc_chckbxTextureSep.gridx = 2;
        gbc_chckbxTextureSep.gridy = 2;
        p2.getContentPane().add(chckbxTextureSep, gbc_chckbxTextureSep);

        chckbxTextureDec = new JCheckBox("Dec");
        chckbxTextureDec.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureDec = new GridBagConstraints();
        gbc_chckbxTextureDec.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureDec.gridx = 3;
        gbc_chckbxTextureDec.gridy = 2;
        p2.getContentPane().add(chckbxTextureDec, gbc_chckbxTextureDec);

        chckbxTextureOverwriteExisting = new JCheckBox("Overwrite existing");
        chckbxTextureOverwriteExisting.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureOverwriteExisting = new GridBagConstraints();
        gbc_chckbxTextureOverwriteExisting.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureOverwriteExisting.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureOverwriteExisting.gridx = 0;
        gbc_chckbxTextureOverwriteExisting.gridy = 1;
        panelTexture.add(chckbxTextureOverwriteExisting,
          gbc_chckbxTextureOverwriteExisting);

        chckbxTextureYearly = new JCheckBox("Yearly");
        chckbxTextureYearly.setEnabled(false);
        GridBagConstraints gbc_chckbxTextureYearly = new GridBagConstraints();
        gbc_chckbxTextureYearly.insets = new Insets(0, 0, 5, 5);
        gbc_chckbxTextureYearly.anchor = GridBagConstraints.WEST;
        gbc_chckbxTextureYearly.gridx = 0;
        gbc_chckbxTextureYearly.gridy = 2;
        panelTexture.add(chckbxTextureYearly, gbc_chckbxTextureYearly);

        JPanel panel_3 = new JPanel();
        panel_3.setBorder(new TitledBorder(null, "Boundries",
          TitledBorder.LEADING, TitledBorder.TOP, null, null));
        GridBagConstraints gbc_panel_6 = new GridBagConstraints();
        gbc_panel_6.gridwidth = 2;
        gbc_panel_6.gridheight = 2;
        gbc_panel_6.insets = new Insets(0, 0, 0, 5);
        gbc_panel_6.fill = GridBagConstraints.BOTH;
        gbc_panel_6.gridx = 0;
        gbc_panel_6.gridy = 5;
        panelTexture.add(panel_3, gbc_panel_6);
        GridBagLayout gbl_panel_6 = new GridBagLayout();
        gbl_panel_6.columnWidths = new int[]{0, 0, 0, 0};
        gbl_panel_6.rowHeights = new int[]{0, 0, 0};
        gbl_panel_6.columnWeights = new double[]{1.0, 1.0, 1.0,
          Double.MIN_VALUE};
        gbl_panel_6.rowWeights = new double[]{0.0, 0.0, Double.MIN_VALUE};
        panel_3.setLayout(gbl_panel_6);

        rdbtnTextureAuto = new JRadioButton("Auto");
        rdbtnTextureAuto.setSelected(true);
        rdbtnTextureAuto.setEnabled(false);
        GridBagConstraints gbc_rdbtnTextureAuto = new GridBagConstraints();
        gbc_rdbtnTextureAuto.anchor = GridBagConstraints.WEST;
        gbc_rdbtnTextureAuto.insets = new Insets(0, 0, 5, 5);
        gbc_rdbtnTextureAuto.gridx = 0;
        gbc_rdbtnTextureAuto.gridy = 0;
        panel_3.add(rdbtnTextureAuto, gbc_rdbtnTextureAuto);
        radioTextureGroup.add(rdbtnTextureAuto);

        lblLowerB = new JLabel("Lower b.");
        lblLowerB.setEnabled(false);
        GridBagConstraints gbc_lblLowerB = new GridBagConstraints();
        gbc_lblLowerB.anchor = GridBagConstraints.SOUTH;
        gbc_lblLowerB.insets = new Insets(0, 0, 5, 5);
        gbc_lblLowerB.gridx = 1;
        gbc_lblLowerB.gridy = 0;
        panel_3.add(lblLowerB, gbc_lblLowerB);

        lblUpperB = new JLabel("Upper b.");
        lblUpperB.setEnabled(false);
        GridBagConstraints gbc_lblUpperB = new GridBagConstraints();
        gbc_lblUpperB.anchor = GridBagConstraints.SOUTH;
        gbc_lblUpperB.insets = new Insets(0, 0, 5, 0);
        gbc_lblUpperB.gridx = 2;
        gbc_lblUpperB.gridy = 0;
        panel_3.add(lblUpperB, gbc_lblUpperB);

        textFieldTextureLower = new JTextField();
        textFieldTextureLower.setEnabled(false);
        GridBagConstraints gbc_textFieldTextureLower = new GridBagConstraints();
        gbc_textFieldTextureLower.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldTextureLower.insets = new Insets(0, 0, 0, 5);
        gbc_textFieldTextureLower.gridx = 1;
        gbc_textFieldTextureLower.gridy = 1;
        panel_3.add(textFieldTextureLower, gbc_textFieldTextureLower);
        textFieldTextureLower.setColumns(10);
        ((AbstractDocument) textFieldTextureLower.getDocument())
          .setDocumentFilter(new MyIntFilter());

        textFieldTextureUpper = new JTextField();
        textFieldTextureUpper.setEnabled(false);
        GridBagConstraints gbc_textFieldTextureUpper = new GridBagConstraints();
        gbc_textFieldTextureUpper.fill = GridBagConstraints.HORIZONTAL;
        gbc_textFieldTextureUpper.gridx = 2;
        gbc_textFieldTextureUpper.gridy = 1;
        panel_3.add(textFieldTextureUpper, gbc_textFieldTextureUpper);
        textFieldTextureUpper.setColumns(10);
        ((AbstractDocument) textFieldTextureUpper.getDocument())
          .setDocumentFilter(new MyIntFilter());

        rdbtnTextureManual = new JRadioButton("Manual");
        rdbtnTextureManual.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent arg0) {
                textFieldTextureUpper.setEnabled(rdbtnTextureManual.isSelected());
                textFieldTextureLower.setEnabled(rdbtnTextureManual.isSelected());
            }
        });
        rdbtnTextureManual.setEnabled(false);
        GridBagConstraints gbc_rdbtnTextureManual = new GridBagConstraints();
        gbc_rdbtnTextureManual.insets = new Insets(0, 0, 0, 5);
        gbc_rdbtnTextureManual.anchor = GridBagConstraints.WEST;
        gbc_rdbtnTextureManual.gridx = 0;
        gbc_rdbtnTextureManual.gridy = 1;
        panel_3.add(rdbtnTextureManual, gbc_rdbtnTextureManual);
        radioTextureGroup.add(rdbtnTextureManual);

        btnTextureCalc = new JButton("Calculate");
        btnTextureCalc.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                calculateTextures();
            }
        });
        btnTextureCalc.setEnabled(false);
        GridBagConstraints gbc_btnTextureCalc = new GridBagConstraints();
        gbc_btnTextureCalc.anchor = GridBagConstraints.EAST;
        gbc_btnTextureCalc.gridheight = 2;
        gbc_btnTextureCalc.fill = GridBagConstraints.VERTICAL;
        gbc_btnTextureCalc.gridx = 2;
        gbc_btnTextureCalc.gridy = 5;
        panelTexture.add(btnTextureCalc, gbc_btnTextureCalc);

        GridBagConstraints gbc_btnStartSimulation = new GridBagConstraints();
        gbc_btnStartSimulation.insets = new Insets(0, 0, 5, 0);
        gbc_btnStartSimulation.fill = GridBagConstraints.BOTH;
        gbc_btnStartSimulation.gridx = 2;
        gbc_btnStartSimulation.gridy = 3;
        add(btnStartSimulation, gbc_btnStartSimulation);

        // checks whether the GMLID objects need to be disabled or not
        enableGMLIDInput();

        // loads the default config at startup
        setValues(new SunpotConfig().getDefaultConfig(true));
        textFieldConfigFilePath.setText("default config");
    }

    // Reads all values from the gui and returns a SunpotConfig file
    private SunpotConfig readGUI() {
        SunpotConfig sunpotConfig = new SunpotConfig();
        sunpotConfig.setHost(textFieldHost.getText());
        sunpotConfig.setPort(readInt(textFieldPort));
        sunpotConfig.setDbname(textFieldDbname.getText());
        sunpotConfig.setUsername(textFieldUsername.getText());
        sunpotConfig.setPassword(new String(passwordField.getPassword()));

        sunpotConfig.setSRID(readInt(textFieldSRID));
        sunpotConfig.setLAT(readDouble(textFieldLAT));
        sunpotConfig.setLON(readDouble(textFieldLON));

        sunpotConfig.setSunPointDistance(readDouble(textFieldPointDistanceSun));
        sunpotConfig.setYear(readInt(textFieldYear));
        sunpotConfig.setLeapYear(checkBoxLeapYear.isSelected());
        sunpotConfig.setStepDays(readInt(textFieldStepDays));
        sunpotConfig.setStepHours(readFloat(textFieldStepHours));
        sunpotConfig.setTimezone(readInt(textFieldTimeZone));

        sunpotConfig.setHemispherePointDistance(
          readDouble(textFieldPointDistanceHemisphere));
        sunpotConfig.setStepAzimut(readFloat(textFieldStepAzimut));
        sunpotConfig.setStepZenit(readDouble(textFieldStepZenit));
        sunpotConfig.setAngleOffset(readDouble(textFieldAngleOffset));

        sunpotConfig.setGridPointDistance(readInt(textFieldPointDistance));
        sunpotConfig.setGridPointOffset(readDouble(textFieldPointOffset));

        sunpotConfig.setOctreeLevel(readInt(textFieldMaxDepth));
        sunpotConfig.setOctreeMaxElem(readInt(textFieldMaxElements));

        sunpotConfig
          .setTransmissivityInitialValues(readDouble(textFieldInitTrams));
        sunpotConfig.setTolerancePercent(readDouble(textFieldTolerance));

        sunpotConfig.setReadWalls(chckbxWallSurfaces.isSelected());
        sunpotConfig.setReadRoofs(chckbxRoofSurfaces.isSelected());
        sunpotConfig.setWriteTriangles(chckbxStoreTriangles.isSelected());
        sunpotConfig.setMaxPoolSize(readInt(textFieldMaxThreads));
        sunpotConfig.setCorePoolSize(readInt(textFieldCoreThreads));
        String psas = comboBoxPoolSize.getSelectedItem().toString();
        if (psas.equals("AGRESSIVE")) {
            sunpotConfig
              .setPoolSizeAdaptionStrategy(PoolSizeAdaptationStrategy.AGGRESSIVE);
        } else if (psas.equals("STEPWISE")) {
            sunpotConfig
              .setPoolSizeAdaptionStrategy(PoolSizeAdaptationStrategy.STEPWISE);
        } else if (psas.equals("NONE")) {
            sunpotConfig
              .setPoolSizeAdaptionStrategy(PoolSizeAdaptationStrategy.NONE);
        }
        sunpotConfig.setQueueSize(readInt(textFieldQueueSize));

        sunpotConfig.setTilelength(readDouble(textFieldTileLength));

        ArrayList<ShadowingFeature> shadingList = new ArrayList<>();
        if (chckbxBuildings.isSelected()) {
            shadingList
              .add(new ShadowingFeature(ShadowingFeatureType.LoD2WallRoof));
        }
        if (chckbxBuildinginstallations.isSelected()) {
            shadingList.add(new ShadowingFeature(
              ShadowingFeatureType.LoD2BuildingInstallation));
        }
        if (chckbxLoD2BldgMultisurface.isSelected()) {
            shadingList.add(
              new ShadowingFeature(ShadowingFeatureType.LoD2BldgMultiSurface));
        }
        if (chckbxLoD2SolitaryVegetationObject.isSelected()) {
            shadingList.add(new ShadowingFeature(
              ShadowingFeatureType.LoD2SolitaryVegetationObject));
        }
        if (chckbxTIN.isSelected()) {
            ShadowingFeature sf = new ShadowingFeature(ShadowingFeatureType.TIN);
            ArrayList<String> GMLIDs = new ArrayList<>();
            for (int i = 0; i < GMLIDModel.size(); i++) {
                GMLIDs.add(GMLIDModel.getElementAt(i));
            }
            sf.setGmlids(GMLIDs);
            shadingList.add(sf);
        }
        sunpotConfig.setShadowingFeatures(shadingList);
        return sunpotConfig;
    }

    // Loads a xml config file to a SunpotConfig
    private void loadConfig() {
        File loadFile = openFileChooserLoadXML();
        if (loadFile != null) {
            chckbxShowPassword.setSelected(false);
            passwordField.setEchoChar('\u25CF');
            SunpotConfig sunpotConfig;
            try {
                sunpotConfig = SunpotConfig.unmarshal(loadFile);
            } catch (Exception e) {
                spl.info("Error loading config file.");
                return;
            }
            setValues(sunpotConfig);
            spl.info("Config loaded succesfully.");
        }
    }

    // Sets all values of the GUI to values from a SunpotConfig
    private void setValues(SunpotConfig sunpotConfig) {

        textFieldHost.setText(sunpotConfig.getHost());
        textFieldPort.setText("" + sunpotConfig.getPort());
        textFieldDbname.setText(sunpotConfig.getDbname());
        textFieldUsername.setText(sunpotConfig.getUsername());
        passwordField.setText(sunpotConfig.getPassword());

        textFieldSRID.setText("" + sunpotConfig.getSRID());
        textFieldLAT.setText("" + sunpotConfig.getLAT());
        textFieldLON.setText("" + sunpotConfig.getLON());

        textFieldPointDistanceSun
          .setText("" + sunpotConfig.getSunPointDistance());
        textFieldYear.setText("" + sunpotConfig.getYear());
        checkBoxLeapYear.setSelected(sunpotConfig.isLeapYear());
        textFieldStepDays.setText("" + sunpotConfig.getStepDays());
        textFieldStepHours.setText("" + sunpotConfig.getStepHours());
        textFieldTimeZone.setText("" + sunpotConfig.getTimezone());

        textFieldPointDistanceHemisphere
          .setText("" + sunpotConfig.getHemispherePointDistance());
        textFieldStepAzimut.setText("" + sunpotConfig.getStepAzimut());
        textFieldStepZenit.setText("" + sunpotConfig.getStepZenit());
        textFieldAngleOffset.setText("" + sunpotConfig.getAngleOffset());

        textFieldPointDistance.setText("" + sunpotConfig.getGridPointDistance());
        textFieldPointOffset.setText("" + sunpotConfig.getGridPointOffset());

        textFieldMaxDepth.setText("" + sunpotConfig.getOctreeLevel());
        textFieldMaxElements.setText("" + sunpotConfig.getOctreeMaxElem());

        textFieldInitTrams
          .setText("" + sunpotConfig.getTransmissivityInitialValues());
        textFieldTolerance.setText("" + sunpotConfig.getTolerancePercent());

        chckbxWallSurfaces.setSelected(sunpotConfig.isReadWalls());
        chckbxRoofSurfaces.setSelected(sunpotConfig.isReadRoofs());
        chckbxStoreTriangles.setSelected(sunpotConfig.isWriteTriangles());
        textFieldMaxThreads.setText("" + sunpotConfig.getMaxPoolSize());
        textFieldCoreThreads.setText("" + sunpotConfig.getCorePoolSize());
        comboBoxPoolSize
          .setSelectedItem(sunpotConfig.getPoolSizeAdaptionStrategy());
        textFieldQueueSize.setText("" + sunpotConfig.getQueueSize());

        textFieldTileLength.setText("" + sunpotConfig.getTilelength());

        GMLIDModel.clear();
        ArrayList<ShadowingFeature> sf = sunpotConfig.getShadowingFeatures();
        for (ShadowingFeature sf2 : sf) {
            if (sf2.getType().equals(ShadowingFeatureType.LoD2WallRoof)) {
                chckbxBuildings.setSelected(true);
            }
            if (sf2.getType()
              .equals(ShadowingFeatureType.LoD2BuildingInstallation)) {
                chckbxBuildinginstallations.setSelected(true);
            }
            if (sf2.getType().equals(ShadowingFeatureType.LoD2BldgMultiSurface)) {
                chckbxLoD2BldgMultisurface.setSelected(true);
            }
            if (sf2.getType()
              .equals(ShadowingFeatureType.LoD2SolitaryVegetationObject)) {
                chckbxLoD2SolitaryVegetationObject.setSelected(true);
            }
            if (sf2.getType().equals(ShadowingFeatureType.TIN)) {
                for (String str : sf2.getGmlids()) {
                    GMLIDModel.addElement(str);
                }
                chckbxTIN.setSelected(true);
                enableGMLIDInput();
            }
        }
    }

    // opens a filechooser to save a xml config file to a destination
    private File openFileChooserSaveXML() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
          "CityGML Files (*.xml)", "xml");
        chooser.addChoosableFileFilter(filter);
        chooser.addChoosableFileFilter(chooser.getAcceptAllFileFilter());
        chooser.setFileFilter(filter);
        String userDir = System.getProperty("user.home");
        chooser.setDialogTitle("Save config as");
        chooser.setSelectedFile(new File(userDir + "/Desktop/config.xml"));
        spl.info("Choose config file save destination...");
        int result = chooser.showOpenDialog(getTopLevelAncestor());
        if (result == JFileChooser.CANCEL_OPTION) {
            spl.info("Saving config file canceled");
            return null;
        }
        File saveFile = chooser.getSelectedFile();
        if (!saveFile.getAbsolutePath().contains(".xml")) {
            saveFile = new File(saveFile.getAbsolutePath() + ".xml");
        }
        textFieldConfigFilePath.setText(saveFile.getAbsolutePath());
        return saveFile;
    }

    // opens a filechooser to choose a xml config file to load from
    private File openFileChooserLoadXML() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
          "CityGML Files (*.xml)", "xml");
        chooser.addChoosableFileFilter(filter);
        chooser.addChoosableFileFilter(chooser.getAcceptAllFileFilter());
        chooser.setFileFilter(filter);
        String userDir = System.getProperty("user.home");
        chooser.setDialogTitle("Load config from");
        chooser.setCurrentDirectory(new File(userDir + "/Desktop"));
        spl.info("Select config file to load...");
        int result = chooser.showOpenDialog(getTopLevelAncestor());
        if (result == JFileChooser.CANCEL_OPTION) {
            spl.info("Loading config file canceled");
            return null;
        }
        File saveFile = chooser.getSelectedFile();
        if (!saveFile.getAbsolutePath().contains(".xml")) {
            saveFile = new File(saveFile.getAbsolutePath() + ".xml");
        }
        textFieldConfigFilePath.setText(saveFile.getAbsolutePath());
        return saveFile;
    }

    // opens a filechooser to choose a folder path for a point cloud (csv)
    // export
    private File openFileChooserSaveCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String userDir = System.getProperty("user.home");
        chooser.setDialogTitle("Save point cloud in folder");
        chooser.setCurrentDirectory(new File(userDir + "/Desktop"));
        spl.info("Choose point cloud destination folder ...");
        int result = chooser.showOpenDialog(getTopLevelAncestor());
        if (result == JFileChooser.CANCEL_OPTION) {
            spl.info("Choosing point cloud folder path canceled");
            return null;
        }
        File saveFile = chooser.getSelectedFile();
        textFieldExpPointCloudPath.setText(saveFile.getAbsolutePath());
        return saveFile;
    }

    // Reads the value of a textfield as Integer
    private int readInt(JTextField textField) {
        if (textField.getText().length() > 0) {
            return Integer.parseInt(textField.getText());
        } else {
            return 0;
        }
    }

    // Reads the value of a textfield as Double
    private double readDouble(JTextField textField) {
        if (textField.getText().length() > 0) {
            return Double.parseDouble(textField.getText());
        } else {
            return 0;
        }
    }

    // Reads the value of a textfield as Float
    private float readFloat(JTextField textField) {
        if (textField.getText().length() > 0) {
            return Float.parseFloat(textField.getText());
        } else {
            return 0;
        }
    }

    // exports a point cloud from the database to a folder
    private void exportCSV(String outputfolder) {
        Connection con = null;
        con = DBController.getConnection();

        PointResultExporter pointResultExporter = new PointResultExporter();
        if (chckbxYearlyAggregated.isSelected()
          && !chckbxMonthlyAggregated.isSelected()) {
            try {
                pointResultExporter.exportYear(con, outputfolder);
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        if (chckbxMonthlyAggregated.isSelected()
          && !chckbxYearlyAggregated.isSelected()) {
            try {
                pointResultExporter.exportMonthly(con, outputfolder);
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        if (chckbxYearlyAggregated.isSelected()
          && chckbxMonthlyAggregated.isSelected()) {
            try {
                pointResultExporter.exportMonthYear(con, outputfolder);
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        if (chckbxFullPointResult.isSelected()) {
            try {
                pointResultExporter.exportFullTableGMLID(con, outputfolder);
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        if (!chckbxYearlyAggregated.isSelected()
          && !chckbxMonthlyAggregated.isSelected()
          && !chckbxFullPointResult.isSelected()) {
            spl.info("Please select at least one export mode!");
        }
    }

    // enables the input of GMLIDs
    private void enableGMLIDInput() {
        btnAdd.setEnabled(chckbxTIN.isSelected());
        btnRemove.setEnabled(chckbxTIN.isSelected());
        btnUp.setEnabled(chckbxTIN.isSelected());
        btnDown.setEnabled(chckbxTIN.isSelected());
        listGMLIDList.setEnabled(chckbxTIN.isSelected());
    }

    // enables the monthly selection of textres to calculate
    private void enableTextureMonths() {
        chckbxTextureJan.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureFeb.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureMar.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureApr.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureMay.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureJun.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureJul.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureAug.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureSep.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureOct.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureNov.setEnabled(chckbxTextureMonthly.isSelected());
        chckbxTextureDec.setEnabled(chckbxTextureMonthly.isSelected());
    }

    // checks if a database connection is established an enables the point cloud
    // and texture export fields
    private void changeCSVTextureFieldsState(boolean state) {
        chckbxYearlyAggregated.setEnabled(state);
        chckbxMonthlyAggregated.setEnabled(state);
        chckbxFullPointResult.setEnabled(state);
        textFieldExpPointCloudPath.setEnabled(state);
        btnExpPointCloudSelectPath.setEnabled(state);

        comboBoxTexture.setEnabled(state);
        chckbxTextureOverwriteExisting.setEnabled(state);
        chckbxTextureYearly.setEnabled(state);
        rdbtnTextureAuto.setEnabled(state);
        rdbtnTextureManual.setEnabled(state);
        chckbxTextureMonthly.setEnabled(state);
        btnTextureCalc.setEnabled(state);
        lblLowerB.setEnabled(state);
        lblUpperB.setEnabled(state);

        if (state == false) {
            btnExportPointCloud.setEnabled(false);
            textFieldExpPointCloudPath.setText("select folder first");
            chckbxTextureMonthly.setSelected(false);
            textFieldTextureLower.setEnabled(false);
            textFieldTextureUpper.setEnabled(false);
        }
    }

    // calculates the textures
    private void calculateTextures() {
        TextureCLI textureCLI = new TextureCLI();

        // sets the connection for the texture exporter
        Connection con = null;
        try {
            con = ObjectRegistry.getInstance().getDatabaseController()
              .getConnection();
        } catch (SQLException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        textureCLI.setConenction(con);

        // check if output should be overwritten
        if (chckbxTextureOverwriteExisting.isSelected())
            textureCLI.setIsTruncadeMode(true);

        // set boundaries if specified
        if (rdbtnTextureManual.isSelected()) {
            textureCLI.setLowerBoundary(
              Integer.parseInt(textFieldTextureLower.getText()));
            textureCLI.setUpperBoundary(
              Integer.parseInt(textFieldTextureUpper.getText()));
        }

        // initialize texture generation strategies
        textureCLI.initializeStrategies();

        // generate yearly textures
        if (chckbxTextureYearly.isSelected())
            textureCLI.generateTexturesYearly();

        // generate monthly textures
        if (chckbxTextureMonthly.isSelected()) {
            List<String> strLst = new ArrayList<>();
            if (chckbxTextureJan.isSelected())
                strLst.add("1");
            if (chckbxTextureFeb.isSelected())
                strLst.add("2");
            if (chckbxTextureMar.isSelected())
                strLst.add("3");
            if (chckbxTextureApr.isSelected())
                strLst.add("4");
            if (chckbxTextureMay.isSelected())
                strLst.add("5");
            if (chckbxTextureJun.isSelected())
                strLst.add("6");
            if (chckbxTextureJul.isSelected())
                strLst.add("7");
            if (chckbxTextureAug.isSelected())
                strLst.add("8");
            if (chckbxTextureSep.isSelected())
                strLst.add("9");
            if (chckbxTextureOct.isSelected())
                strLst.add("10");
            if (chckbxTextureNov.isSelected())
                strLst.add("11");
            if (chckbxTextureDec.isSelected())
                strLst.add("12");
            textureCLI.setMonthArguments(strLst);
            textureCLI.generateTexturesMonthly();
        }
        if (!chckbxTextureYearly.isSelected()
          && !chckbxTextureMonthly.isSelected()) {
            spl.info("Please select either Yearly, Monthly or both!");
        }
    }

    @Override
    public void handleEvent(Event event) {
        // TODO Auto-generated method stub
        if (event.getEventType() == GlobalEvents.DATABASE_CONNECTION_STATE) {
            if (ObjectRegistry.getInstance().getDatabaseController()
              .isConnected()) {
                changeCSVTextureFieldsState(true);
            } else {
                changeCSVTextureFieldsState(false);

            }
        }
    }
}
