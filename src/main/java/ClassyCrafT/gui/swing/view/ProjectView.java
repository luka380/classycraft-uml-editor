package ClassyCrafT.gui.swing.view;

import ClassyCrafT.AppCore;
import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.controller.FrameworkMouseListener;
import ClassyCrafT.gui.swing.controller.Listeners.AbstractCTreeModelListener;
import ClassyCrafT.gui.swing.controller.ProjectController;
import ClassyCrafT.gui.swing.model.CTreeModelEvent;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.*;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class ProjectView extends JPanel {
    public static StateManager stateManager = new StateManager();
    private final CObModel<CTreeNodeComposite> selectedPP;
    private final CObModel<CNodeModel> treeModel;
    private final ProjectController controller;
    protected JLabel projectName;
    protected JLabel creatorName;
    @Getter
    protected JTabbedPane tabbedPane;
    protected CustomToolBox customToolBox;
    protected Point zoomScale;
    private CTreeNode lastNode;

    public ProjectView(ProjectController controller, CObModel<CTreeNodeComposite> selectedPP, CObModel<CNodeModel> treeModel) {
        super();
        this.controller = controller;
        this.selectedPP = selectedPP;
        this.treeModel = treeModel;

        projectName = new JLabel();
        creatorName = new JLabel();
        tabbedPane = new JTabbedPane();
        customToolBox = new CustomToolBox();
        zoomScale = new Point(100, 100);
        lastNode = new CProject("init", "init");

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

        selectedPP.addSubscriber(obj -> {
            //TODO REMOVE ALL SUB-CHILDREN LISTENERS FOR NULL POINTER EXCEPTION
            lastNode.removeAllSubscribers();
            projectName.setText(controller.getProjectName());
            creatorName.setText(controller.getProjectCreator());
            CTreeNodeComposite selectedNode = selectedPP.getObject();
            tabbedPane.removeAll();

            if (selectedNode == null) return;

            lastNode = selectedNode;
            selectedNode.addSubscriber(new projectSub());

            controller.getTabs().forEach(tab -> {
                tab.getTabPanel().removeAllSubscribers();
                addTab(tab.getTabPanel());
            });
        });

        treeModel.getObject().addListener(new AbstractCTreeModelListener() {
            @Override
            public void nodeValueChanged(CTreeModelEvent e) {
                for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                    if (tabbedPane.getTitleAt(i).equals(e.old))
                        tabbedPane.setTitleAt(i, e.affectedNode.getName());
                }
            }
        });

        tabbedPane.addChangeListener(e -> {
            DiagramView dv = (DiagramView) tabbedPane.getSelectedComponent();
            if (dv != null) {
                AppCore.actionManager.getAction(ActionManager.ActionType.UndoAction).setEnabled(dv.commandManager.undoBtn);
                AppCore.actionManager.getAction(ActionManager.ActionType.RedoAction).setEnabled(dv.commandManager.redoBtn);
            }
        });
    }

    private void addTab(CDiagram diagram) {
        DiagramView dv = new DiagramView(diagram);
        FrameworkMouseListener mouseListener = new FrameworkMouseListener(dv);
        dv.panel.addMouseListener(mouseListener);
        dv.panel.addMouseMotionListener(mouseListener);
        dv.panel.addMouseWheelListener(mouseListener);
        tabbedPane.add(diagram.getName(), dv);
    }

    private class projectSub implements Subscriber<CTreeNodeEvent> {

        @Override
        public void update(CTreeNodeEvent message) {
            switch (message.getChangeType()) {
                case NodeValueChanged:
                    projectName.setText(controller.getProjectName());
                    creatorName.setText(controller.getProjectCreator());
                    break;

                case NodeChildAdded:
                    if (message.getChange() instanceof CDiagram) addTab((CDiagram) message.getChange());
                    break;

                case NodeChildRemoved:
                    Arrays.stream(tabbedPane.getComponents()).forEach(component -> {
                        if (((DiagramView) (component)).diagram == message.getChange())
                            tabbedPane.remove(component);
                    });
                    break;
            }
        }
    }
}
