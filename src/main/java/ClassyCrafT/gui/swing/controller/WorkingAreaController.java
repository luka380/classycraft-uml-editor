package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.CListModel;
import ClassyCrafT.gui.swing.model.Pair;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class WorkingAreaController {

    private CListModel<Pair<String, JPanel>> tabs;
    public MouseEvent mouseEvent = null;
    private Consumer<CTreeModel> treeCons;

    public WorkingAreaController(CListModel<Pair<String, JPanel>> tabs) {
        this.tabs = tabs;
    }

    public void updateTree(Consumer<CTreeModel> notify) {
        treeCons = notify;
    }

    public void branch2Tapped(MouseEvent e) {
        mouseEvent = e;
        List<Pair<String, JPanel>> list = new ArrayList<>();
        CTreeItem item = (CTreeItem) e.getSource();

        try {
            int index = ApplicationFramework.workingAreaView.getcTreeImp().model.getIndexOfChild(item.getParent(), item);
            if (index == -1) {
                tabs.setTabCons(new ArrayList<>());
            }
        } catch (Exception exception) {
            //to do later update
        }

        if (item == null || item.getNode() == null || !(item.getNode() instanceof CTreeNodeComposite))
            return;

        CTreeNode node = item.getNode();
        for (CTreeNode nodes : ((CTreeNodeComposite) node).getChildren()) {
            if (nodes instanceof CDiagram)
                list.add(new Pair<>(nodes.getName(), new JPanel()));
        }
        tabs.setTabCons(list);
    }
}
