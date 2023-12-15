package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.PatternsAndImplementations.Factory.MainFactory;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.*;
import ClassyCrafT.gui.swing.view.SwitchOptionPane;

import javax.swing.*;
import java.util.List;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class WorkingAreaController {
    private final CObModel<CNodeModel> treeModel;
    private final CObModel<CTreeNode> selectedItem;
    private final CObModel<CTreeNodeComposite> selectedPP;

    public WorkingAreaController(CObModel<CNodeModel> treeModel, CObModel<CTreeNode> selectedItem, CObModel<CTreeNodeComposite> selectedPP) {
        this.treeModel = treeModel;
        this.selectedItem = selectedItem;
        this.selectedPP = selectedPP;
    }

    public void branch2Tapped(CTreeNode node) {
        if (node instanceof CProject || node instanceof CPackage)
            selectedPP.setObject((CTreeNodeComposite) node);
        else {
            Utils.publishActionImpossible();
        }
    }

    public void setSelected(CTreeNode node) {
        this.selectedItem.setObject(node);
    }

    public void removeAction() {
        if (selectedItem.getObject() == null || selectedItem.getObject() instanceof ProjectExplorer) {
            publishActionImpossible();
            return;
        }

        if(selectedItem.getObject() instanceof DiagramElement)
        {
            publishActionImpossible("Deleting a diagram element is done thru Delete button");
            return;
        }

        treeModel.getObject().removeNodeFromParent(selectedItem.getObject());
        selectedItem.setObject(null);
    }

    public void addAction() {
        CTreeNode node = selectedItem.getObject();

        if (!(node instanceof CTreeNodeComposite)) {
            publishActionImpossible();
            return;
        }

        SwitchOptionPane panel;
        if (node instanceof CPackage) {
            panel = new SwitchOptionPane(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE));
        } else if (node instanceof CProject) {
            panel = new SwitchOptionPane(List.of(MainFactory.Type.PACKAGE));
        } else if (node instanceof ProjectExplorer) {
            panel = new SwitchOptionPane(List.of(MainFactory.Type.PROJECT));
        } else
            return;

        if (JOptionPane.showConfirmDialog(null, panel, "Select type:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return;

        if (panel.commtype == null)
            return;

        MainFactory factory = new MainFactory();
        CTreeNode child = (CTreeNode) factory.getFactory(panel.commtype).create();
        if (child == null)
            return;

        ApplicationFramework.treeModel.getObject().insertNodeInto(child, (CTreeNodeComposite) node);
    }
}
