package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.gui.swing.controller.DoubleClickAction;
import ClassyCrafT.gui.swing.controller.ProjectController;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import lombok.Getter;

import javax.swing.*;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;

public class WorkingAreaView extends JSplitPane {

    public final WorkingAreaController controller;
    public final CObModel<CTreeModel> treeModel;
    private final CObModel<CTreeNodeComposite> selectedPP;
    @Getter
    protected CTreeImp cTreeImp = new CTreeImp();
    protected CTreeView projectExplorerView = cTreeImp.generateTree(new ProjectExplorer("Project explorer"));
    protected JScrollPane treeScroll = new JScrollPane(projectExplorerView);
    protected ProjectView projectView;
    private CTreeItem item;

    public WorkingAreaView(WorkingAreaController controller, CObModel<CTreeModel> treeModel, CObModel<CTreeNodeComposite> selectedPP) {
        super();
        this.controller = controller;
        this.selectedPP = selectedPP;
        this.treeModel = treeModel;
        treeModel.setObject(cTreeImp.model);

        CObModel<DiagramView> selected = new CObModel<>(null);
        ProjectController projectController = new ProjectController(selectedPP, selected);
        projectView = new ProjectView(projectController, selectedPP, this.treeModel);

        this.setLeftComponent(treeScroll);
        this.setRightComponent(projectView);
        this.setOneTouchExpandable(true);
        this.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        this.setResizeWeight(0.2);
        this.setPreferredSize(Utils.getDimensionForPercentage((JComponent) this.getParent(), 1));

        initComponents();
    }

    //Listeners

    private void initComponents() {
        projectExplorerView.addMouseListener(new DoubleClickAction((p) -> {
            if (cTreeImp.getSelectedNode().getNode() instanceof CProject || cTreeImp.getSelectedNode().getNode() instanceof CPackage)
                item = cTreeImp.getSelectedNode();
            controller.branch2Tapped(cTreeImp.getSelectedNode());
        }));

        projectExplorerView.addTreeSelectionListener((e) -> controller.setSelected((CTreeItem) projectExplorerView.getLastSelectedPathComponent()));

        cTreeImp.model.addTreeModelListener(new TreeModelListener() {
            @Override
            public void treeNodesChanged(TreeModelEvent e) {
                controller.branch2Tapped(item);
            }

            @Override
            public void treeNodesInserted(TreeModelEvent e) {
                controller.branch2Tapped(item);
            }

            @Override
            public void treeNodesRemoved(TreeModelEvent e) {
                controller.branch2Tapped(item);
            }

            @Override
            public void treeStructureChanged(TreeModelEvent e) {
                controller.branch2Tapped(item);
            }
        });

        treeModel.addSubscriber(obj -> controller.branch2Tapped(item));
    }
}
