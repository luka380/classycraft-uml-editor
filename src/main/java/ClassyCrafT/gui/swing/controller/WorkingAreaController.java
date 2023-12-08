package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.SwitchOptionPane;

import javax.swing.tree.TreePath;
import java.util.Date;
import java.util.List;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class WorkingAreaController {
    private final CObModel<CTreeModel> treeModel;
    private final CObModel<CTreeItem> selectedItem;
    private final CObModel<CTreeNodeComposite> selectedPP;

    public WorkingAreaController(CObModel<CTreeModel> treeModel, CObModel<CTreeItem> selectedItem, CObModel<CTreeNodeComposite> selectedPP) {
        this.treeModel = treeModel;
        this.selectedItem = selectedItem;
        this.selectedPP = selectedPP;
    }

    public void branch2Tapped(CTreeItem item) {
        if (item == null)
            return;
        if (!treeModel.getObject().exists(item)) {
            selectedPP.setObject(null);
            return;
        }

        if (item.getNode() != null && item.getNode() instanceof CProject || item.getNode() instanceof CPackage) {
//            if(selectedPP.getObject() == null) {
//                selectedPP.setObject((CTreeNodeComposite) item.getNode());
//                return;
//            }
//            if(!selectedPP.getObject().equals(item.getNode()))
                selectedPP.setObject((CTreeNodeComposite) item.getNode());
        } else
            publishActionImpossible();
    }

    public void setSelected(CTreeItem node) {
        this.selectedItem.setObject(node);
    }

    public void removeAction() {
        CTreeItem selectedNode = selectedItem.getObject();

        if (selectedNode == null || selectedNode.getNode() instanceof ProjectExplorer) {
            publishActionImpossible();
            return;
        }

        treeModel.getObject().removeNodeFromParent(selectedNode);
        selectedItem.setObject(null);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void addAction() {
        CTreeItem parent = selectedItem.getObject();

        if (selectedItem.getObject() == null || parent.getNode() == null || !(parent.getNode() instanceof CTreeNodeComposite)) {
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
        } else if (parent instanceof ProjectExplorer) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT), item, this::get);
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
        treeModel.getObject().insertNodeInto(child, item);
        ApplicationFramework.workingAreaView.getCTreeImp().view.expandPath(new TreePath(item.getPath()));


        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child added", new Date());
        Utils.getMessageGenerator().publish(message);
    }
}
