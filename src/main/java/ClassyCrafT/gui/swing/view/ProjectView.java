package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.State.StateManager;
import ClassyCrafT.Project_Explorer.CTreeModel;
import ClassyCrafT.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.controller.FrameworkMouseListener;
import ClassyCrafT.gui.swing.controller.ProjectController;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProjectView extends JPanel {
    public static StateManager stateManager = new StateManager();
    private final CObModel<CTreeNodeComposite> selectedPP;
    private final CObModel<CTreeModel> treeModel;
    private final ProjectController controller;
    protected JLabel projectName = new JLabel();
    protected JLabel creatorName = new JLabel();
    protected JTabbedPane tabbedPane = new JTabbedPane();
    protected CustomToolBox customToolBox = new CustomToolBox();
    protected Point zoomScale = new Point(100, 100);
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
                tab.getTabPanel().removeAllSubscribers();
                DiagramView dv = new DiagramView(tab.getTabPanel());
                FrameworkMouseListener mouseListener = new FrameworkMouseListener(dv);
                dv.panel.addMouseListener(mouseListener);
                dv.panel.addMouseMotionListener(mouseListener);
                tabbedPane.add(tab.getTabName(), dv);
            }

            if (selectedTab != -1 && selectedTab < tabbedPane.getTabCount())
                tabbedPane.setSelectedIndex(selectedTab);
        });
    }

    private void align() {
        projectName.setAlignmentX(Component.CENTER_ALIGNMENT);
        creatorName.setAlignmentX(Component.CENTER_ALIGNMENT);
        customToolBox.setAlignmentX(Component.RIGHT_ALIGNMENT);
    }
}
