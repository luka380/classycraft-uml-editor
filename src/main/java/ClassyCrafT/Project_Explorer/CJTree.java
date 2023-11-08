package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.MainFactory;
import com.sun.tools.javac.Main;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.function.Supplier;

public class CJTree extends JTree {
    public FolderFileEditor editor = new FolderFileEditor();
    private Supplier<CJTreeNode> newNode;

    public CJTree() {
        super(new CJTreeModel(new CPackage("package", null)));
        init(null);
    }


    public CJTree(CJTreeNode component) {
        super(new CJTreeModel(component));
        init(component);
    }

    private void init(CJTreeNode node) {
        this.setCellRenderer(new CCellRenderer());
        this.showsRootHandles = false;
        this.setDragEnabled(true);

        this.addTreeExpansionListener(new TreeExpansionListener() {
            @Override
            public void treeExpanded(TreeExpansionEvent event) {
//                TreePath path = event.getPath();
//                CJTreeNodeInt node = (CJTreeNodeInt) path.getLastPathComponent();
//
//                if (node instanceof ProjectFactory) {
//                    editor.openProject((ProjectFactory) node);
//                }
            }

            @Override
            public void treeCollapsed(TreeExpansionEvent event) {
//                TreePath path = event.getPath();
//                CJTreeNodeInt node = (CJTreeNodeInt) path.getLastPathComponent();
//                if (node instanceof ProjectFactory) {
//                    editor.closeProject((ProjectFactory) node);
//                }
            }
        });
//        this.setDropMode(DropMode.ON_OR_INSERT);
        this.setComponentPopupMenu(getMenuForTreeNode(null, this.treeModel.getRoot()));
        if (node != null)
            this.setModel(new CJTreeModel(node));
    }

    private ActionListener getAddNodeActionListener(CJTreeNode node, Supplier<CJTreeNode> newNode) {
        return e -> {
            CJTreeNode childNode = newNode.get();
            if (node != null) {
                node.addChild(childNode);
                editor.createFile(childNode);
                this.updateUI();
            }
        };
    }

    private ActionListener getDeleteNodeActionListener(CJTreeNode node) {
        return e -> {
            if (node != null) {
                CJTreeNode parent = node.parent;
                parent.removeChildren(node);
                File file = node.file;
                editor.deleteFile(file);
                this.updateUI();
            }
        };
    }

    @Override
    public String convertValueToText(Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        return ((CJTreeNode) value).name;
    }

    @Override
    public Point getPopupLocation(MouseEvent e) {
        if (e == null) return new Point(0, 0);
        TreePath path = getClosestPathForLocation(e.getX(), e.getY());
        Object selected = path != null ? path.getLastPathComponent() : null;
        setComponentPopupMenu(getMenuForTreeNode(getComponentPopupMenu(), selected));
        setSelectionPath(path);
        return e.getPoint();
    }

    JMenuItem getJMenuItem(String text, CJTreeNode parentNode, Supplier<CJTreeNode> childNode, boolean mode) {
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

        CJTreeNode node = (CJTreeNode) treeNode;

        MainFactory factory = new MainFactory();

        if (treeNode instanceof CPackage) {
            menu.add(getJMenuItem("Add Diagram", node, ()->{return (CDiagram)factory.getFactory(MainFactory.Type.DIAGRAM).create();}, true));
            menu.add(getJMenuItem("Add Package", node, ()->{return (CPackage)factory.getFactory(MainFactory.Type.PACKAGE).create();}, true));
            menu.add(getJMenuItem("Delete Package", node, null, false));
        } else if (treeNode instanceof CProject) {
            menu.add(getJMenuItem("Add Diagram", node, ()->{return (CDiagram)factory.getFactory(MainFactory.Type.DIAGRAM).create();}, true));
            menu.add(getJMenuItem("Add Package", node, ()->{return (CPackage)factory.getFactory(MainFactory.Type.PACKAGE).create();}, true));
            menu.add(getJMenuItem("Delete Project", node, null, false));
        } else if (treeNode instanceof CFolder) {
            menu.add(getJMenuItem("Add Project", node, ()->{return (CProject)factory.getFactory(MainFactory.Type.PROJECT).create();}, true));
            menu.add(getJMenuItem("Add File", node, ()->{return (CFile)factory.getFactory(MainFactory.Type.FILE).create();}, true));
            menu.add(getJMenuItem("Add Folder", node, ()->{return (CFolder)factory.getFactory(MainFactory.Type.FOLDER).create();}, true));
            menu.add(getJMenuItem("Delete Folder", node, null, false));
        } else if (treeNode instanceof CFile) {
            menu.add(getJMenuItem("Delete File", node, null, false));
        } else if (treeNode instanceof CDiagram) {
            menu.add(getJMenuItem("Delete Diagram", node, null, false));
        }

        JMenuItem item = new JMenuItem("Refresh");
        item.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editor.discover();
            }
        });
        menu.add(item);

        return menu;
    }
}
