package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.TreePath;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class CTreeViewController {

    private Consumer<Void> updateT;

    private CTreeView view;

    public CTreeViewController(CTreeView view) {
        this.view = view;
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

        } else if (((CTreeItem) treeNode).getNode() instanceof CFolder) {
            menu.add(getJMenuItem("Add Project", node, () -> new CTreeItem((CProject) factory.getFactory(MainFactory.Type.PROJECT).create()), true));
            menu.add(getJMenuItem("Add File", node, () -> new CTreeItem((CFile) factory.getFactory(MainFactory.Type.FILE).create()), true));
            menu.add(getJMenuItem("Add Folder", node, () -> new CTreeItem((CFolder) factory.getFactory(MainFactory.Type.FOLDER).create()), true));
            menu.add(getJMenuItem("Delete Folder", node, null, false));

        } else if (((CTreeItem) treeNode).getNode() instanceof CFile) {
            menu.add(getJMenuItem("Delete File", node, null, false));

        } else if (((CTreeItem) treeNode).getNode() instanceof CDiagram) {
            menu.add(getJMenuItem("Delete Diagram", node, null, false));

        } else if (((CTreeItem) treeNode).getNode() instanceof ProjectExplorer) {
            menu.add(getJMenuItem("Add Project", node, () -> new CTreeItem((CProject) factory.getFactory(MainFactory.Type.PROJECT).create()), true));
            menu.add(getJMenuItem("Add File", node, () -> new CTreeItem((CFile) factory.getFactory(MainFactory.Type.FILE).create()), true));
            menu.add(getJMenuItem("Add Folder", node, () -> new CTreeItem((CFolder) factory.getFactory(MainFactory.Type.FOLDER).create()), true));

        }

        JMenuItem item = new JMenuItem("Refresh");
//        item.addActionListener(new AbstractAction() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                editor.discover();
//            }
//        });
        menu.add(item);

        return menu;
    }

    private ActionListener getAddNodeActionListener(CTreeItem node, Supplier<CTreeItem> newNode) {
        return e -> {
            CTreeItem child = newNode.get();
            node.add(child);
            CTreeNode childNode = child.getNode();
            CTreeNodeComposite parent = (CTreeNodeComposite) node.getNode();
//                editor.createFile(childNode);
            parent.addChild(childNode);
            view.expandPath(new TreePath(node.getPath()));
            updateT.accept(null);

            MouseEvent er = ApplicationFramework.workingAreaView.controller.mouseEvent;
            if (er == null)
                return;
            ApplicationFramework.workingAreaView.controller.branch2Tapped(er);
        };
    }

    private ActionListener getDeleteNodeActionListener(CTreeItem node) {
        return e -> {
            if (node != null) {
                CTreeItem parent = (CTreeItem) node.getParent();
                parent.remove(node);
                CTreeNode nodi = node.getNode();
                ((CTreeNodeComposite) (parent.getNode())).removeChild(nodi);
//                File file = node.file;
//                editor.deleteFile(file);
                MouseEvent er = ApplicationFramework.workingAreaView.controller.mouseEvent;
                if (er == null)
                    return;
                ApplicationFramework.workingAreaView.controller.branch2Tapped(er);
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
                CTreeView view = (CTreeView) event.getSource();
                CTreeItem item = (CTreeItem) event.getPath().getLastPathComponent();
                view.expandPath(new TreePath(item.getPath()));
            }
        };
    }
}
