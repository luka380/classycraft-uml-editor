package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableListModel;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableModel;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.model.Tab;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.SwitchOptionPane;

import javax.swing.*;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class WorkingAreaController {
    private static CObservableModel<CTreeModel> treeModel = null;
    private final CObservableListModel<Tab> tabs;
    private final CObservableModel<Pair<String, String>> strings;
    public CTreeItem selected = null;
    public MouseEvent mouseEvent = null;

    public WorkingAreaController(CObservableListModel<Tab> tabs, CObservableModel<CTreeModel> treeModel, CObservableModel<Pair<String, String>> strings) {
        this.strings = strings;
        this.tabs = tabs;
        WorkingAreaController.treeModel = treeModel;
    }

    public void branch2Tapped(MouseEvent e) {
        List<Tab> list = new ArrayList<>();
        CTreeItem item = (CTreeItem) e.getSource();

        int index = treeModel.getObject().getIndexOfChild(item.getParent(), item);
        if (index == -1) {
            tabs.setTabCons(new ArrayList<>());
            strings.setObject(new Pair<>(null, null));
            return;
        }

        if (item.getNode() == null || !(item.getNode() instanceof CTreeNodeComposite) || !(item.getNode() instanceof CProject || item.getNode() instanceof CPackage)) {
            if(!(item.getNode() instanceof CDiagram))
                publishActionImpossible();
            return;
        }

        CTreeNode node = item.getNode();
        for (CTreeNode nodes : ((CTreeNodeComposite) node).getChildren()) {
            if (nodes instanceof CDiagram)
                list.add(new Tab(nodes.getName(), new DiagramView()));
        }
        tabs.setTabCons(list);
        if(node instanceof CProject)
            strings.setObject(new Pair<>(node.getName(), ((CProject) node).projectCreator));
        if(node instanceof CPackage)
            strings.setObject(new Pair<>(node.getName(), null));
        mouseEvent = e;
    }

    public void setSelected(CTreeItem node) {
        this.selected = node;
    }

    public void removeAction(ActionEvent e) {
        CTreeItem selectedNode = selected;

        if (selectedNode == null || selectedNode.getNode() instanceof ProjectExplorer) {
            publishActionImpossible();
            return;
        }

        CTreeItem parent = (CTreeItem) selectedNode.getParent();
        parent.remove(selectedNode);
        removeSubChildren(selectedNode);
        ((CTreeNodeComposite) parent.getNode()).removeChild(selectedNode.getNode());

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);

        selected = null;
        treeModel.setObject(treeModel.getObject());
        if (mouseEvent != null)
            branch2Tapped(mouseEvent);
    }

    public void addAction(ActionEvent e) {
        CTreeItem parent = selected;

        if (selected == null || parent.getNode() == null || !(parent.getNode() instanceof CTreeNodeComposite)) {
            publishActionImpossible();
            return;
        }

        startGetting((CTreeNodeComposite) parent.getNode(), parent);
    }


    private void startGetting(CTreeNodeComposite parent, CTreeItem item) {
        if (parent instanceof CPackage) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE), item, this::get);
        } else if (parent instanceof CProject) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE), item, this::get);
        } else if (parent instanceof CFolder) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT, MainFactory.Type.FILE, MainFactory.Type.FOLDER), item, this::get);
        } else if (parent instanceof ProjectExplorer) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT, MainFactory.Type.FILE, MainFactory.Type.FOLDER), item, this::get);
        }
    }

    private void get(Pair<MainFactory.Type, CTreeItem> pair) {
        MainFactory.Type y = pair.getLeft();
        CTreeItem item = pair.getRight();

        if (y == null)
            return;

        MainFactory factory = new MainFactory();
        CTreeNode node = (CTreeNode) factory.getFactory(y).create();

        if (node == null)
            return;

        for (CTreeNode checkNode : ((CTreeNodeComposite) item.getNode()).children) {
            if (node.getName().equals(checkNode.getName())) {
                Utils.publishNameAlreadyUsed();
                return;
            }
        }

        CTreeItem child = new CTreeItem(node);
        ((CTreeNodeComposite) item.getNode()).addChild(node);
        item.add(child);

        treeModel.setObject(treeModel.getObject());
        ApplicationFramework.workingAreaView.getcTreeImp().view.expandPath(new TreePath(item.getPath()));


        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child added", new Date());
        Utils.getMessageGenerator().publish(message);

        if (mouseEvent != null)
            branch2Tapped(mouseEvent);
    }

    private void removeSubChildren(CTreeItem bigParent) {
        if (bigParent.isLeaf())
            return;

        Enumeration<TreeNode> enumr = bigParent.children();
        while (enumr.hasMoreElements()) {
            CTreeItem item = (CTreeItem) enumr.nextElement();
            removeSubChildren(item);
            try {
                item.removeAllChildren();
                ((CTreeNodeComposite) item.getNode()).children.clear();
            } catch (Exception e) {
                //TO do future update
            }
        }
    }
}
