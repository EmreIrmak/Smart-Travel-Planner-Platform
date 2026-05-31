package view;

import models.City;
import patterns.command.*;
import patterns.composite.Activity;
import patterns.composite.ActivityPlan;
import patterns.composite.CustomActivity;
import patterns.decorator.*;
import patterns.iterator.*;
import patterns.strategy.*;
import repository.CityRepository;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private CommandManager commandManager;
    private WeatherChartsPanel chartsPanel;
    
    // City Mapping
    private Map<City, ActivityPlan> cityPlans;
    private City activeCity;
    
    // Lists
    private DefaultListModel<City> allCityListModel;
    private JList<City> allCityList;
    private DefaultListModel<City> filteredCityListModel;
    private JList<City> filteredCityList;
    
    // Combos
    private JComboBox<String> strategyCombo;
    private JComboBox<String> weatherFilterCombo;
    
    // Planner UI
    private JCheckBox cbMuseum, cbShopping, cbPark, cbCityCenter;
    private JTextField txtCustomLabel, txtCustomCost, txtCustomHours;
    private JTextArea txtPreview;
    private JLabel lblPreviewTotal;
    
    // Tree UI
    private JTree activityTree;
    private DefaultTreeModel treeModel;
    private JTextField txtPlanName;
    private JLabel lblTreeHeader;

    public MainFrame(WeatherChartsPanel chartsPanel) {
        this.commandManager = new CommandManager();
        this.cityPlans = new HashMap<>();
        this.chartsPanel = chartsPanel;

        setTitle("Smart Travel Planner Platform - Extended");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        initComponents();
        loadAllCities();
        applyFiltering(); // Initialize filtered list
    }

    private void initComponents() {
        // --- TOP: Control Area ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Filtering & Sorting"));
        
        strategyCombo = new JComboBox<>(new String[]{"Sort by Name", "Sort by Population", "Sort by Area"});
        strategyCombo.addActionListener(e -> applySorting());
        
        weatherFilterCombo = new JComboBox<>(new String[]{"All Weather", "Sunny", "Cloudy", "Rainy", "Snowy"});
        weatherFilterCombo.addActionListener(e -> applyFiltering());
        
        topPanel.add(new JLabel("Strategy:"));
        topPanel.add(strategyCombo);
        topPanel.add(new JLabel("Weather Filter:"));
        topPanel.add(weatherFilterCombo);
        add(topPanel, BorderLayout.NORTH);

        // --- MAIN SPLIT ---
        // 1. Lists Panel (Left Split)
        allCityListModel = new DefaultListModel<>();
        allCityList = new JList<>(allCityListModel);
        allCityList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        allCityList.addListSelectionListener(e -> setActiveCity(allCityList.getSelectedValue()));
        JScrollPane allScroll = new JScrollPane(allCityList);
        allScroll.setBorder(BorderFactory.createTitledBorder("List of All Cities"));
        
        filteredCityListModel = new DefaultListModel<>();
        filteredCityList = new JList<>(filteredCityListModel);
        filteredCityList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        filteredCityList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && filteredCityList.getSelectedValue() != null) {
                setActiveCity(filteredCityList.getSelectedValue());
                allCityList.clearSelection();
            }
        });
        JScrollPane filteredScroll = new JScrollPane(filteredCityList);
        filteredScroll.setBorder(BorderFactory.createTitledBorder("Weather-Filtered Cities"));
        
        JSplitPane leftVerticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, allScroll, filteredScroll);
        leftVerticalSplit.setResizeWeight(0.5);
        leftVerticalSplit.setDividerLocation(250);

        // 2. Middle & Right Split
        JSplitPane plannerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // --- PLANNER PANEL (Middle) ---
        JPanel plannerPanel = new JPanel(new BorderLayout(5, 5));
        plannerPanel.setBorder(BorderFactory.createTitledBorder("Planner"));
        
        JPanel activitiesPanel = new JPanel(new GridLayout(4, 1));
        activitiesPanel.setBorder(BorderFactory.createTitledBorder("Available Activities"));
        cbMuseum = new JCheckBox("Visit Museum (2.0 h, $18.0)");
        cbCityCenter = new JCheckBox("Visit City Center (1.5 h, $0.0)");
        cbShopping = new JCheckBox("Visit Shopping Mall (2.0 h, $25.0)");
        cbPark = new JCheckBox("Walk in the Park (1.0 h, $7.0)");
        
        // Add listeners to update preview
        java.awt.event.ActionListener previewUpdater = e -> updatePreview();
        cbMuseum.addActionListener(previewUpdater);
        cbCityCenter.addActionListener(previewUpdater);
        cbShopping.addActionListener(previewUpdater);
        cbPark.addActionListener(previewUpdater);
        
        activitiesPanel.add(cbMuseum);
        activitiesPanel.add(cbCityCenter);
        activitiesPanel.add(cbShopping);
        activitiesPanel.add(cbPark);
        
        JPanel customActPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customActPanel.setBorder(BorderFactory.createTitledBorder("Add New Activity Option"));
        txtCustomLabel = new JTextField(10);
        txtCustomCost = new JTextField(4);
        txtCustomHours = new JTextField(4);
        JButton btnAddCustom = new JButton("Add Custom Activity Option");
        btnAddCustom.addActionListener(e -> addCustomActivityOption());
        
        customActPanel.add(new JLabel("Label:")); customActPanel.add(txtCustomLabel);
        customActPanel.add(new JLabel("Cost:")); customActPanel.add(txtCustomCost);
        customActPanel.add(new JLabel("Hours:")); customActPanel.add(txtCustomHours);
        customActPanel.add(btnAddCustom);
        
        JPanel middleTop = new JPanel(new BorderLayout());
        middleTop.add(activitiesPanel, BorderLayout.NORTH);
        middleTop.add(customActPanel, BorderLayout.CENTER);
        plannerPanel.add(middleTop, BorderLayout.NORTH);
        
        txtPreview = new JTextArea();
        txtPreview.setEditable(false);
        // Make font much larger and readable
        txtPreview.setFont(new Font("SansSerif", Font.BOLD, 14)); 
        txtPreview.setMargin(new Insets(10, 10, 10, 10)); // Add some breathing room
        
        JScrollPane previewScroll = new JScrollPane(txtPreview);
        previewScroll.setBorder(BorderFactory.createTitledBorder("Plan Preview"));
        plannerPanel.add(previewScroll, BorderLayout.CENTER);
        
        JPanel previewBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblPreviewTotal = new JLabel("Preview total: 0.0 hours / $0.0");
        JButton btnAddSelected = new JButton("Add Selected Activities");
        btnAddSelected.addActionListener(e -> addSelectedActivities());
        previewBottom.add(lblPreviewTotal);
        previewBottom.add(btnAddSelected);
        plannerPanel.add(previewBottom, BorderLayout.SOUTH);
        
        plannerSplit.setLeftComponent(plannerPanel);
        
        // --- TREE PANEL (Right) ---
        JPanel treePanel = new JPanel(new BorderLayout(5, 5));
        treePanel.setBorder(BorderFactory.createTitledBorder("Activity Tree"));
        lblTreeHeader = new JLabel("Active city: None");
        treePanel.add(lblTreeHeader, BorderLayout.NORTH);
        
        JPanel addPlanPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPlanPanel.setBorder(BorderFactory.createTitledBorder("Add Composite Plan Node"));
        txtPlanName = new JTextField(15);
        JButton btnAddPlanNode = new JButton("Add Plan Node");
        btnAddPlanNode.addActionListener(e -> addCompositeNode());
        addPlanPanel.add(new JLabel("Plan name:"));
        addPlanPanel.add(txtPlanName);
        addPlanPanel.add(btnAddPlanNode);
        
        JPanel treeMain = new JPanel(new BorderLayout());
        treeMain.add(addPlanPanel, BorderLayout.NORTH);
        
        treeModel = new DefaultTreeModel(new DefaultMutableTreeNode("No City Selected"));
        activityTree = new JTree(treeModel);
        activityTree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        // Make tree font a bit bigger too for better UX
        activityTree.setFont(new Font("SansSerif", Font.PLAIN, 14)); 
        
        treeMain.add(new JScrollPane(activityTree), BorderLayout.CENTER);
        treePanel.add(treeMain, BorderLayout.CENTER);
        
        JPanel treeCmds = new JPanel(new GridLayout(2, 3, 5, 5));
        JButton btnRemove = new JButton("Remove Selected Node");
        JButton btnUp = new JButton("Move Up");
        JButton btnDown = new JButton("Move Down");
        JButton btnClear = new JButton("Clear Active City Tree");
        JButton btnUndo = new JButton("Undo");
        JButton btnRedo = new JButton("Redo");
        
        btnRemove.addActionListener(e -> removeSelectedNode());
        btnUp.addActionListener(e -> moveNode(true));
        btnDown.addActionListener(e -> moveNode(false));
        btnClear.addActionListener(e -> clearActiveTree());
        btnUndo.addActionListener(e -> { commandManager.undo(); refreshTree(); });
        btnRedo.addActionListener(e -> { commandManager.redo(); refreshTree(); });
        
        treeCmds.add(btnRemove); treeCmds.add(btnUp); treeCmds.add(btnDown);
        treeCmds.add(btnClear); treeCmds.add(btnUndo); treeCmds.add(btnRedo);
        treePanel.add(treeCmds, BorderLayout.SOUTH);
        
        plannerSplit.setRightComponent(treePanel);
        plannerSplit.setResizeWeight(0.5);
        
        // --- Assemble Main Horizontal Split (Lists vs Planner+Tree) ---
        JSplitPane mainHorizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftVerticalSplit, plannerSplit);
        mainHorizontalSplit.setResizeWeight(0.2); // Give ~20% of horizontal space to lists initially
        mainHorizontalSplit.setDividerLocation(250);

        // --- Assemble Main Vertical Split (Center vs Charts) ---
        JSplitPane mainVerticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, mainHorizontalSplit, chartsPanel);
        mainVerticalSplit.setResizeWeight(0.7); // Give ~70% of vertical space to top area initially
        mainVerticalSplit.setDividerLocation(450); // Initial height for the top portion
        
        add(mainVerticalSplit, BorderLayout.CENTER);
    }

    private void loadAllCities() {
        allCityListModel.clear();
        for (City c : CityRepository.getInstance().getCities()) {
            allCityListModel.addElement(c);
        }
    }

    private void applySorting() {
        List<City> currentList = new ArrayList<>();
        for (int i = 0; i < filteredCityListModel.size(); i++) {
            currentList.add(filteredCityListModel.getElementAt(i));
        }

        SortStrategy strategy;
        int idx = strategyCombo.getSelectedIndex();
        if (idx == 0) strategy = new NameSortStrategy();
        else if (idx == 1) strategy = new PopulationSortStrategy();
        else strategy = new AreaSortStrategy();

        strategy.sort(currentList);
        filteredCityListModel.clear();
        for(City c : currentList) filteredCityListModel.addElement(c);
    }

    private void applyFiltering() {
        int idx = weatherFilterCombo.getSelectedIndex();
        List<City> allCities = CityRepository.getInstance().getCities();
        
        filteredCityListModel.clear();
        if (idx == 0) {
            for(City c : allCities) filteredCityListModel.addElement(c);
        } else {
            CityIterator iterator = null;
            if (idx == 1) iterator = new SunnyIterator(allCities);
            else if (idx == 2) iterator = new CloudyIterator(allCities);
            else if (idx == 3) iterator = new RainyIterator(allCities);
            else if (idx == 4) iterator = new SnowyIterator(allCities);
            
            while (iterator != null && iterator.hasNext()) {
                filteredCityListModel.addElement(iterator.next());
            }
        }
        applySorting();
    }

    private void setActiveCity(City city) {
        if (city == null) return;
        this.activeCity = city;
        lblTreeHeader.setText("Active city: " + city.getName());
        
        if (!cityPlans.containsKey(city)) {
            cityPlans.put(city, new ActivityPlan(city.getName() + " Root Plan"));
        }
        
        updatePreview();
        refreshTree();
    }

    private void updatePreview() {
        if (activeCity == null) {
            txtPreview.setText("Please select a city first.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Active city: ").append(activeCity.getName()).append("\n");
        sb.append("Population: ").append(activeCity.getPopulation()).append("\n");
        sb.append("Area: ").append(activeCity.getArea()).append(" km²\n");
        sb.append(String.format("Current weather: %s, %.1f°C\n\n", activeCity.getCurrentWeatherState(), activeCity.getCurrentTemperature()));

        sb.append("Selected activities to be added under the active composite node:\n");
        
        Activity base = new CityActivity(activeCity);
        if (cbCityCenter.isSelected()) {
            sb.append("- Visit City Center [1.5 h, $0.0]\n");
            base = new CityCenterVisit(base);
        }
        if (cbMuseum.isSelected()) {
            sb.append("- Visit Museum [2.0 h, $18.0]\n");
            base = new MuseumVisit(base);
        }
        if (cbShopping.isSelected()) {
            sb.append("- Visit Shopping Mall [2.0 h, $25.0]\n");
            base = new ShoppingMallVisit(base);
        }
        if (cbPark.isSelected()) {
            sb.append("- Walk in the Park [1.0 h, $7.0]\n");
            base = new ParkVisit(base);
        }
        
        sb.append("\nDecorator-based preview summary:\n");
        sb.append(base.getDescription()).append("\n");
        sb.append("Total time: ").append(base.getHours()).append(" hours\n");
        sb.append("Total cost: $").append(base.getCost()).append("\n");
        
        txtPreview.setText(sb.toString());
        lblPreviewTotal.setText(String.format("Preview total: %.1f hours / $%.1f", base.getHours(), base.getCost()));
    }

    private void addCustomActivityOption() {
        try {
            String name = txtCustomLabel.getText().trim();
            double cost = Double.parseDouble(txtCustomCost.getText().trim());
            double hours = Double.parseDouble(txtCustomHours.getText().trim());
            
            if (name.isEmpty()) return;
            
            JCheckBox customCb = new JCheckBox(name + " (" + hours + " h, $" + cost + ")");
            customCb.putClientProperty("CustomActivity", new CustomActivity(name, cost, hours));
            
            JPanel activitiesPanel = (JPanel) cbMuseum.getParent();
            activitiesPanel.setLayout(new GridLayout(activitiesPanel.getComponentCount() + 1, 1));
            activitiesPanel.add(customCb);
            customCb.addActionListener(e -> updatePreview());
            
            activitiesPanel.revalidate();
            activitiesPanel.repaint();
            
            txtCustomLabel.setText("");
            txtCustomCost.setText("");
            txtCustomHours.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid cost or hours input.");
        }
    }

    private ActivityPlan getSelectedCompositeNode() {
        if (activeCity == null) return null;
        TreePath path = activityTree.getSelectionPath();
        if (path != null) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
            if (node.getUserObject() instanceof ActivityPlan) {
                return (ActivityPlan) node.getUserObject();
            } else if (node.getParent() != null) {
                DefaultMutableTreeNode parent = (DefaultMutableTreeNode) node.getParent();
                if (parent.getUserObject() instanceof ActivityPlan) {
                    return (ActivityPlan) parent.getUserObject();
                }
            }
        }
        return cityPlans.get(activeCity); // default to root
    }

    private void addSelectedActivities() {
        if (activeCity == null) return;
        ActivityPlan target = getSelectedCompositeNode();
        if (target == null) return;

        List<Command> cmds = new ArrayList<>();
        
        if (cbCityCenter.isSelected()) cmds.add(new AddActivityCommand(target, new CustomActivity("Visit City Center", 0.0, 1.5)));
        if (cbMuseum.isSelected()) cmds.add(new AddActivityCommand(target, new CustomActivity("Visit Museum", 18.0, 2.0)));
        if (cbShopping.isSelected()) cmds.add(new AddActivityCommand(target, new CustomActivity("Visit Shopping Mall", 25.0, 2.0)));
        if (cbPark.isSelected()) cmds.add(new AddActivityCommand(target, new CustomActivity("Walk in the Park", 7.0, 1.0)));
        
        // Handle custom checkboxes
        JPanel activitiesPanel = (JPanel) cbMuseum.getParent();
        for (Component c : activitiesPanel.getComponents()) {
            if (c instanceof JCheckBox && c != cbCityCenter && c != cbMuseum && c != cbShopping && c != cbPark) {
                JCheckBox cb = (JCheckBox) c;
                if (cb.isSelected()) {
                    CustomActivity ca = (CustomActivity) cb.getClientProperty("CustomActivity");
                    if (ca != null) {
                        cmds.add(new AddActivityCommand(target, new CustomActivity(ca.getDescription(), ca.getCost(), ca.getHours())));
                    }
                }
            }
        }
        
        if (!cmds.isEmpty()) {
            commandManager.executeCommand(new MacroCommand(cmds));
            refreshTree();
        }
    }

    private void addCompositeNode() {
        if (activeCity == null) return;
        String name = txtPlanName.getText().trim();
        if (name.isEmpty()) return;
        
        ActivityPlan target = getSelectedCompositeNode();
        if (target == null) return;
        
        ActivityPlan newNode = new ActivityPlan(name);
        commandManager.executeCommand(new AddActivityCommand(target, newNode));
        txtPlanName.setText("");
        refreshTree();
    }

    private void removeSelectedNode() {
        TreePath path = activityTree.getSelectionPath();
        if (path == null) return;
        
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
        if (node.isRoot()) return; // Can't remove root
        
        DefaultMutableTreeNode parent = (DefaultMutableTreeNode) node.getParent();
        ActivityPlan parentPlan = (ActivityPlan) parent.getUserObject();
        Activity toRemove = (Activity) node.getUserObject();
        
        commandManager.executeCommand(new RemoveActivityCommand(parentPlan, toRemove));
        refreshTree();
    }

    private void moveNode(boolean up) {
        TreePath path = activityTree.getSelectionPath();
        if (path == null) return;
        
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
        if (node.isRoot()) return;
        
        DefaultMutableTreeNode parent = (DefaultMutableTreeNode) node.getParent();
        ActivityPlan parentPlan = (ActivityPlan) parent.getUserObject();
        Activity toMove = (Activity) node.getUserObject();
        
        Command cmd = up ? new MoveActivityUpCommand(parentPlan, toMove) : new MoveActivityDownCommand(parentPlan, toMove);
        commandManager.executeCommand(cmd);
        refreshTree();
    }

    private void clearActiveTree() {
        if (activeCity == null) return;
        ActivityPlan root = cityPlans.get(activeCity);
        commandManager.executeCommand(new ClearPlanCommand(root));
        refreshTree();
    }

    private void refreshTree() {
        if (activeCity == null) {
            treeModel.setRoot(new DefaultMutableTreeNode("No City Selected"));
            return;
        }
        
        ActivityPlan rootPlan = cityPlans.get(activeCity);
        DefaultMutableTreeNode rootNode = buildTreeNode(rootPlan);
        treeModel.setRoot(rootNode);
        
        // Expand all rows
        for (int i = 0; i < activityTree.getRowCount(); i++) {
            activityTree.expandRow(i);
        }
    }

    private DefaultMutableTreeNode buildTreeNode(Activity activity) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(activity);
        if (activity instanceof ActivityPlan) {
            ActivityPlan plan = (ActivityPlan) activity;
            for (Activity child : plan.getActivities()) {
                node.add(buildTreeNode(child));
            }
        }
        return node;
    }
}
