package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.PatternsAndImplementations.Factory.MainFactory;
import ClassyCrafT.gui.swing.model.Project_Explorer.*;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class CTreeController {

    private final CNodeModel model;
    private Consumer<Void> updateT;

    public CTreeController(CNodeModel model) {
        this.model = model;
    }

    JMenuItem getJMenuItem(String text, CTreeNode parentNode, Supplier<CTreeNode> childNode, boolean mode) {
        JMenuItem item = new JMenuItem(text);

        if (mode) {
            item.addActionListener(getAddNodeActionListener(parentNode, childNode));
        } else
            item.addActionListener(getDeleteNodeActionListener(parentNode));

        return item;
    }

    public JPopupMenu getMenuForTreeNode(JPopupMenu menu, CTreeNode treeNode) {
        if (menu == null) menu = new JPopupMenu("Menu:");
        menu.removeAll();

        MainFactory factory = new MainFactory();

        if (treeNode instanceof CPackage) {
            menu.add(getJMenuItem("Add Diagram", treeNode, () -> (CDiagram) factory.getFactory(MainFactory.Type.DIAGRAM).create(), true));
            menu.add(getJMenuItem("Add Package", treeNode, () -> (CPackage) factory.getFactory(MainFactory.Type.PACKAGE).create(), true));
            menu.add(getJMenuItem("Delete Package", treeNode, null, false));

        } else if (treeNode instanceof CProject) {
            menu.add(getJMenuItem("Add Diagram", treeNode, () -> (CDiagram) factory.getFactory(MainFactory.Type.DIAGRAM).create(), true));
            menu.add(getJMenuItem("Add Package", treeNode, () -> (CPackage) factory.getFactory(MainFactory.Type.PACKAGE).create(), true));
            menu.add(getJMenuItem("Delete Project", treeNode, null, false));

        } else if (treeNode instanceof CDiagram) {
            menu.add(getJMenuItem("Delete Diagram", treeNode, null, false));

        } else if (treeNode instanceof ProjectExplorer) {
            menu.add(getJMenuItem("Add Project", treeNode, () -> (CProject) factory.getFactory(MainFactory.Type.PROJECT).create(), true));
        }

        return menu;
    }

    private ActionListener getAddNodeActionListener(CTreeNode node, Supplier<CTreeNode> newNode) {
        return e -> {
            CTreeNode child = newNode.get();
            if (child == null) {
                Utils.publishActionImpossible();
                return;
            }
            model.insertNodeInto(child, (CTreeNodeComposite) node);
            updateT.accept(null);
        };
    }

    private ActionListener getDeleteNodeActionListener(CTreeNode node) {
        return e -> {
            if (node != null) {
                model.removeNodeFromParent(node);
            }
            updateT.accept(null);
        };
    }

    public void updateTree(Consumer<Void> cons) {
        updateT = cons;
    }
}
