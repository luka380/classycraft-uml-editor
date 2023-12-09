package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.State.StateManager;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.gui.swing.controller.FrameworkMouseListener;
import ClassyCrafT.gui.swing.controller.ProjectController;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class ProjectView extends JPanel {
    public static StateManager stateManager = new StateManager();
    private final CObModel<CTreeNodeComposite> selectedPP;
    private final CObModel<CNodeModel> treeModel;
    private final ProjectController controller;
    protected JLabel projectName = new JLabel();
    protected JLabel creatorName = new JLabel();
    protected JTabbedPane tabbedPane = new JTabbedPane();
    protected CustomToolBox customToolBox = new CustomToolBox();
    protected Point zoomScale = new Point(100, 100);
    private CTreeNode lastnode = new CProject("init", "init");

    public ProjectView(ProjectController controller, CObModel<CTreeNodeComposite> selectedPP, CObModel<CNodeModel> treeModel) {
        super();
        this.controller = controller;
        this.selectedPP = selectedPP;
        this.treeModel = treeModel;

        BoxLayout ly = new BoxLayout(this, BoxLayout.Y_AXIS);
        this.setLayout(ly);

        projectName.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createHorizontalGlue());
        creatorName.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(Box.createHorizontalGlue());
        customToolBox.setAlignmentX(Component.RIGHT_ALIGNMENT);
        add(Box.createHorizontalGlue());

        this.add(projectName);
        this.add(creatorName);
        this.add(customToolBox);
        this.add(tabbedPane);

        initComponents();
    }

    private void initComponents() {

        selectedPP.addSubscriber(obj -> {// TODO RENAMING DOESN'T WORK, ON CHANGING THE OBJECT SUBSCRIBERS SHOULD BE ERASED!, Text won't update correctly
            lastnode.removeAllSubscribers();
            projectName.setText(controller.getProjectName());
            creatorName.setText(controller.getProjectCreator());

            if (selectedPP.getObject() == null) {
                tabbedPane.removeAll();
                return;
            }

            lastnode = selectedPP.getObject();
            selectedPP.getObject().addSubscriber(new projectSub());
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
        });
    }

    private class projectSub implements Subscriber<CTreeNodeEvent> {

        @Override
        public void update(CTreeNodeEvent message) {
            if (message.getChangeType().equals(CTreeNodeEvent.ChangeType.NodeValueChanged)) {
                projectName.setText(controller.getProjectName());
                creatorName.setText(controller.getProjectCreator());

            } else if (message.getChangeType().equals(CTreeNodeEvent.ChangeType.NodeChildAdded)) {
                if (message.getChange() instanceof CDiagram) {
                    CDiagram diagram = (CDiagram) message.getChange();
                    DiagramView dv = new DiagramView(diagram);
                    FrameworkMouseListener mouseListener = new FrameworkMouseListener(dv);
                    dv.panel.addMouseListener(mouseListener);
                    dv.panel.addMouseMotionListener(mouseListener);
                    tabbedPane.add(diagram.getName(), dv);
                }
            } else if (message.getChangeType().equals(CTreeNodeEvent.ChangeType.NodeChildRemoved)) {
                Arrays.stream(tabbedPane.getComponents()).
                        forEach(component -> {
                            if (((DiagramView) (component)).diagram == message.getChange()) {
                                tabbedPane.remove(component);
                            }
                        });
            }
        }
    }
}
