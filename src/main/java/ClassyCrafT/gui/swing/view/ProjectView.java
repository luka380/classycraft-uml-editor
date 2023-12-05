package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.State.StateManager;
import ClassyCrafT.Project_Explorer.CTreeModel;
import ClassyCrafT.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.FrameworkMouseListener;
import ClassyCrafT.gui.swing.controller.ProjectController;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;

public class ProjectView extends JPanel {
    public static StateManager stateManager = new StateManager();
    private final CObModel<CTreeNodeComposite> selectedPP;
    private final CObModel<CTreeModel> treeModel;
    private final ProjectController controller;
    protected JLabel projectName = new JLabel();
    protected JLabel creatorName = new JLabel();
    protected JTabbedPane tabbedPane = new JTabbedPane();
    protected CustomToolBox customToolBox = new CustomToolBox();
    private int selectedTab = 0;

    public ProjectView(ProjectController controller, CObModel<CTreeNodeComposite> selectedPP, CObModel<CTreeModel> treeModel) {
        super();
        this.controller = controller;
        this.selectedPP = selectedPP;
        this.treeModel = treeModel;

        BoxLayout ly = new BoxLayout(this, BoxLayout.Y_AXIS);
        this.setLayout(ly);

        align();

        this.add(projectName);
        this.add(creatorName);
        this.add(customToolBox);
        this.add(tabbedPane);

        initComponents();
    }

    private void initComponents() {
        selectedPP.addSubscriber(obj -> {
            selectedTab = tabbedPane.getSelectedIndex();
            tabbedPane.removeAll();
            projectName.setText(controller.getProjectName());
            creatorName.setText(controller.getProjectCreator());
            for (Tab tab : controller.getTabs()) {
                DiagramView dv = new DiagramView(tab.getTabPanel());
                FrameworkMouseListener mouseListener = new FrameworkMouseListener(dv);
                dv.addMouseListener(mouseListener);
                dv.addMouseMotionListener(mouseListener);
                tabbedPane.add(tab.getTabName(), dv);
            }
            if(selectedTab!= -1 && selectedTab < tabbedPane.getTabCount())
                tabbedPane.setSelectedIndex(selectedTab);
        });
    }

    private void align(){
        projectName.setAlignmentX(Component.CENTER_ALIGNMENT);
        creatorName.setAlignmentX(Component.CENTER_ALIGNMENT);
        customToolBox.setAlignmentX(Component.RIGHT_ALIGNMENT);
    }
}
