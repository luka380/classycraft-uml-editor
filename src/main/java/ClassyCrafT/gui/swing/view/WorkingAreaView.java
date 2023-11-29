package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.gui.swing.controller.DoubleClickAction;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableListModel;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableModel;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;


public class WorkingAreaView extends JSplitPane {

    public final WorkingAreaController controller;
    private final CObservableModel<CTreeModel> treeModel;
    protected CTreeImp cTreeImp = new CTreeImp();
    protected CTreeView projectExplorerView = cTreeImp.generateTree(new ProjectExplorer("Project explorer"));
    protected JScrollPane treeScroll = new JScrollPane(projectExplorerView);
    protected ProjectView projectView;

    protected CObservableModel<CProject> selectedProject;
    protected CObservableModel<Tab> selectedTab;

    public WorkingAreaView(CObservableListModel<Tab> tabs, CObservableModel<CTreeModel> treeModel) {
        projectView = new ProjectView(tabs, strings);
        this.treeModel = treeModel;

        this.controller = new WorkingAreaController(tabs, treeModel, strings);

        projectView.setPreferredSize(Utils.getDimensionForPercentage(this, 0.7));
        treeScroll.setPreferredSize(Utils.getDimensionForPercentage(this, 0.3));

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
            p.setSource(cTreeImp.getSelectedNode());
            controller.branch2Tapped(p);
        }));

        projectExplorerView.addTreeSelectionListener((e) -> controller.setSelected((CTreeItem) projectExplorerView.getLastSelectedPathComponent()));

        treeModel.addSubscriber(new CObservableModel.CModelSubscriberAdapter<>() {
            @Override
            public void update(TransferObject<CTreeModel> obj) {
                projectExplorerView.updateUI();
            }
        });
    }

    //Getters and setters
    public CTreeImp getcTreeImp() {
        return cTreeImp;
    }
}
