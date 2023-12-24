package ClassyCrafT.gui.swing.view;

import ClassyCrafT.gui.swing.Tree.CTreeImp;
import ClassyCrafT.gui.swing.Tree.CTreeItem;
import ClassyCrafT.gui.swing.Tree.CTreeView;
import ClassyCrafT.gui.swing.controller.DoubleClickAction;
import ClassyCrafT.gui.swing.controller.Listeners.AbstractCTreeModelListener;
import ClassyCrafT.gui.swing.controller.ProjectController;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.CTreeModelEvent;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CNodeModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.model.Project_Explorer.ProjectExplorer;
import lombok.Getter;

import javax.swing.*;

public class WorkingAreaView extends JSplitPane {

    public final WorkingAreaController controller;
    public final CObModel<CNodeModel> treeModel;
    private final CObModel<CTreeNodeComposite> selectedPP;
    @Getter
    protected CTreeImp cTreeImp = new CTreeImp();
    protected CTreeView treeView = cTreeImp.generateTree(new ProjectExplorer("Project explorer"));
    protected JScrollPane treeScroll = new JScrollPane(treeView);
    @Getter
    protected ProjectView projectView;

    public WorkingAreaView(WorkingAreaController controller, CObModel<CNodeModel> treeModel, CObModel<CTreeNodeComposite> selectedPP) {
        super();
        this.controller = controller;
        this.selectedPP = selectedPP;
        this.treeModel = treeModel;
        treeModel.setObject(cTreeImp.nodeModel);

        ProjectController projectController = new ProjectController(selectedPP);
        projectView = new ProjectView(projectController, selectedPP, treeModel);

        this.setLeftComponent(treeScroll);
        this.setRightComponent(projectView);
        this.setOneTouchExpandable(true);
        this.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        this.setResizeWeight(0.2);

        initComponents();
    }

    private void initComponents() {
        treeView.addMouseListener(new DoubleClickAction(p -> controller.branch2Tapped(cTreeImp.getSelectedNode().getNode())));
        treeView.addTreeSelectionListener(e -> controller.setSelected(treeView.getLastSelectedPathComponent() == null ? null : ((CTreeItem) treeView.getLastSelectedPathComponent()).getNode()));
        treeModel.getObject().addListener(new AbstractCTreeModelListener() {
            @Override
            public void nodeRemoved(CTreeModelEvent e) {
                if (!treeModel.getObject().exists(selectedPP.getObject()))
                    selectedPP.setObject(null);
            }
        });
    }
}
