package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Publisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Project_Explorer.CTreeImp;
import ClassyCrafT.Project_Explorer.CTreeModel;
import ClassyCrafT.Project_Explorer.CTreeView;
import ClassyCrafT.gui.swing.controller.DoubleClickAction;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.Pair;

import javax.swing.*;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.util.List;
import java.util.SimpleTimeZone;


public class WorkingAreaView extends JSplitPane {

    public WorkingAreaController controller;
    protected WorkingAreaView thisView = this;
    protected CTreeImp cTreeImp = new CTreeImp(null);
    protected CTreeView projectExplorerView = cTreeImp.generateTree(null);
    protected JScrollPane treeScroll = new JScrollPane(projectExplorerView);
    protected JTabbedPane tabbedPane = new JTabbedPane();

    public WorkingAreaView() {
        this.controller = new WorkingAreaController();
        controller.updateTab(this::updateTab);
        controller.updateTree(this::updateTree);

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

    protected void updateTab(List<Pair<String, JPanel>> tabItems) {
        tabbedPane.removeAll();
        tabItems.forEach((p) -> tabbedPane.add(p.getLeft(), p.getRight()));
    }

    protected void updateTree(CTreeModel model) {
        CTreeView pev = (CTreeView) treeScroll.getViewport().getView();
        pev.setModel(model);
    }

    //Listeners

    private void initComponents() {
        projectExplorerView.addMouseListener(new DoubleClickAction((p) -> {
            p.setSource(cTreeImp.getSelectedNode());
            controller.branch2Tapped(p);
        }));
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
