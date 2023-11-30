package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.TreePath;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class CTreeController {

    private final CTreeModel model;
    private Consumer<Void> updateT;

    public CTreeController(CTreeModel model) {
        this.model = model;
    }

    JMenuItem getJMenuItem(String text, CTreeItem parentNode, Supplier<CTreeItem> childNode, boolean mode) {
        JMenuItem item = new JMenuItem(text);

        if (mode) {
            item.addActionListener(getAddNodeActionListener(parentNode, childNode));
        } else
            item.addActionListener(getDeleteNodeActionListener(parentNode));

        return item;
    }

    public JPopupMenu getMenuForTreeNode(JPopupMenu menu, Object treeNode) {
        if (menu == null) menu = new JPopupMenu("Menu:");
        menu.removeAll();

        CTreeItem node = (CTreeItem) treeNode;

        MainFactory factory = new MainFactory();

        if (((CTreeItem) treeNode).getNode() instanceof CPackage) {
            menu.add(getJMenuItem("Add Diagram", node, () -> new CTreeItem((CDiagram) factory.getFactory(MainFactory.Type.DIAGRAM).create()), true));
            menu.add(getJMenuItem("Add Package", node, () -> new CTreeItem((CPackage) factory.getFactory(MainFactory.Type.PACKAGE).create()), true));
            menu.add(getJMenuItem("Delete Package", node, null, false));

        } else if (((CTreeItem) treeNode).getNode() instanceof CProject) {
            menu.add(getJMenuItem("Add Diagram", node, () -> new CTreeItem((CDiagram) factory.getFactory(MainFactory.Type.DIAGRAM).create()), true));
            menu.add(getJMenuItem("Add Package", node, () -> new CTreeItem((CPackage) factory.getFactory(MainFactory.Type.PACKAGE).create()), true));
            menu.add(getJMenuItem("Delete Project", node, null, false));

        } else if (((CTreeItem) treeNode).getNode() instanceof CDiagram) {
            menu.add(getJMenuItem("Delete Diagram", node, null, false));

        } else if (((CTreeItem) treeNode).getNode() instanceof ProjectExplorer) {
            menu.add(getJMenuItem("Add Project", node, () -> new CTreeItem((CProject) factory.getFactory(MainFactory.Type.PROJECT).create()), true));
        }

        return menu;
    }

    private ActionListener getAddNodeActionListener(CTreeItem node, Supplier<CTreeItem> newNode) {
        return e -> {
            CTreeItem child = newNode.get();
            if (child == null || child.getNode() == null) {
                Utils.publishActionImpossible();
                return;
            }
            model.insertNodeInto(child, node, node.getChildCount());
            ApplicationFramework.workingAreaView.getCTreeImp().view.expandPath(new TreePath(node.getPath()));
            updateT.accept(null);
        };
    }

    private ActionListener getDeleteNodeActionListener(CTreeItem node) {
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

    public TreeExpansionListener getExpandListener() {
        return new TreeExpansionListener() {
            @Override
            public void treeExpanded(TreeExpansionEvent event) {
            }

            @Override
            public void treeCollapsed(TreeExpansionEvent event) {
                CTreeItem item = (CTreeItem) event.getPath().getLastPathComponent();
                ApplicationFramework.workingAreaView.getCTreeImp().view.expandPath(new TreePath(item.getPath()));
            }
        };
    }
}
