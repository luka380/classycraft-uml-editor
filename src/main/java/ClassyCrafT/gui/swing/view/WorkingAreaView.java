package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.Project_Explorer.CTreeImp;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.Project_Explorer.CTreeModel;
import ClassyCrafT.Project_Explorer.CTreeView;
import ClassyCrafT.gui.swing.controller.DoubleClickAction;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableListModel;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableModel;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;


public class WorkingAreaView extends JSplitPane {

    public final WorkingAreaController controller;
    private final CObservableListModel<Tab> tabs;
    private final CObservableModel<CTreeModel> treeModel;
    protected WorkingAreaView thisView = this;
    protected CTreeImp cTreeImp = new CTreeImp(null);
    protected CTreeView projectExplorerView = cTreeImp.generateTree(null);
    protected JScrollPane treeScroll = new JScrollPane(projectExplorerView);
    protected JTabbedPane tabbedPane = new JTabbedPane();

    public WorkingAreaView(CObservableListModel<Tab> tabs, CObservableModel<CTreeModel> treeModel) {
        this.tabs = tabs;
        this.treeModel = treeModel;

        this.controller = new WorkingAreaController(tabs, treeModel);

        tabbedPane.setPreferredSize(Utils.getDimensionForPercentage(this, 0.7));
        treeScroll.setPreferredSize(Utils.getDimensionForPercentage(this, 0.3));

        this.setLeftComponent(treeScroll);
        this.setRightComponent(tabbedPane);
        this.setOneTouchExpandable(true);
        this.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
        this.setResizeWeight(0.2);
        this.setPreferredSize(Utils.getDimensionForPercentage((JComponent) this.getParent(), 1));
        this.addComponentListener(getComponentListener());

        initComponents();
    }

    //Listeners

    private void initComponents() {
        projectExplorerView.addMouseListener(new DoubleClickAction((p) -> {
            p.setSource(cTreeImp.getSelectedNode());
            controller.branch2Tapped(p);
        }));

        projectExplorerView.addTreeSelectionListener((e)-> controller.setSelected((CTreeItem) projectExplorerView.getLastSelectedPathComponent()));

        tabs.addSubscriber(new CObservableListModel.CListModelSubscriberAdapter<>() {
            @Override
            public void update(TransferObject<Tab> obj) {
                tabbedPane.removeAll();
                obj.getChange().forEach((p) -> tabbedPane.add(p.getLeft(), p.getRight()));
            }
        });

        treeModel.addSubscriber(new CObservableModel.CModelSubscriberAdapter<>() {
            @Override
            public void update(TransferObject<CTreeModel> obj) {
                projectExplorerView.updateUI();
            }
        });
    }

    protected ComponentListener getComponentListener() {
        return new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                thisView.setPreferredSize(Utils.getDimensionForPercentage((JComponent) thisView.getParent(), 1));
                tabbedPane.setPreferredSize(Utils.getDimensionForPercentage(thisView, 0.3));
                treeScroll.setPreferredSize(Utils.getDimensionForPercentage(thisView, 0.7));

                thisView.setMinimumSize(Utils.getDimensionForPercentage((JComponent) thisView.getParent(), 1));
                tabbedPane.setMinimumSize(Utils.getDimensionForPercentage(thisView, 0.1));
                treeScroll.setMinimumSize(Utils.getDimensionForPercentage(thisView, 0.1));
            }
        };
    }

    //Getters and setters
    public CTreeImp getcTreeImp() {
        return cTreeImp;
    }
}
