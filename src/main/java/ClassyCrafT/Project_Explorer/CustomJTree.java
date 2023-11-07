package ClassyCrafT.Project_Explorer;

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

public class CustomJTree extends JTree {
    public FolderFileEditor editor = new FolderFileEditor();
    private Supplier<CustomJTreeNode> newNode;

    public CustomJTree() {
        super(new CustomJTreeModel(new Package("package")));
        init(null);
    }


    public CustomJTree(CustomJTreeNode component) {
        super(new CustomJTreeModel(component));
        init(component);
    }

    private void init(CustomJTreeNode node) {
        this.setCellRenderer(new CustomCellRenderer());
        this.showsRootHandles = false;
        this.setDragEnabled(true);

        this.addTreeExpansionListener(new TreeExpansionListener() {
            @Override
            public void treeExpanded(TreeExpansionEvent event) {
//                TreePath path = event.getPath();
//                CustomJTreeNode node = (CustomJTreeNode) path.getLastPathComponent();
//
//                if (node instanceof Project) {
//                    editor.openProject((Project) node);
//                }
            }

            @Override
            public void treeCollapsed(TreeExpansionEvent event) {
//                TreePath path = event.getPath();
//                CustomJTreeNode node = (CustomJTreeNode) path.getLastPathComponent();
//                if (node instanceof Project) {
//                    editor.closeProject((Project) node);
//                }
            }
        });
//        this.setDropMode(DropMode.ON_OR_INSERT);
        this.setComponentPopupMenu(getMenuForTreeNode(null, this.treeModel));
        if (node != null)
            this.setModel(node);
    }

    private ActionListener getAddNodeActionListener(CustomJTreeNode node, Supplier<CustomJTreeNode> newNode) {
        return e -> {
            CustomJTreeNode childNode = newNode.get();
            if (node != null) {
                node.addChild(childNode);
                editor.createFile(childNode);
                this.updateUI();
            }
        };
    }

    private ActionListener getDeleteNodeActionListener(CustomJTreeNode node) {
        return e -> {
            if (node != null) {
                CustomJTreeNode parent = node.parent;
                parent.removeChildren(node);
                File file = node.file;
                editor.deleteFile(file);
                this.updateUI();
            }
        };
    }

    @Override
    public String convertValueToText(Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        return ((CustomJTreeNode) value).name;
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

    JMenuItem getJMenuItem(String text, CustomJTreeNode parentNode, Supplier<CustomJTreeNode> childNode, boolean mode) {
        JMenuItem item = new JMenuItem(text);

        if (mode) {
            item.addActionListener(getAddNodeActionListener(parentNode, childNode));
        } else
            item.addActionListener(getDeleteNodeActionListener(parentNode));

        return item;
    }

    Diagram getDiagram() {
        String name = null;
        while (name == null)
            name = JOptionPane.showInputDialog("Enter name: ");
        return new Diagram(name, null);
    }

    CustomFolder getCustomFolder() {
        String name = null;
        while (name == null)
            name = JOptionPane.showInputDialog("Enter name: ");
        return new CustomFolder(name);
    }

    CustomFile getCustomFile() {
        String name = null;
        while (name == null)
            name = JOptionPane.showInputDialog("Enter name: ");
        return new CustomFile(name, null);
    }

    Project getProject() {
        String name = null;
        while (name == null)
            name = JOptionPane.showInputDialog("Enter name: ");

        String creator = null;
        while (creator == null)
            creator = JOptionPane.showInputDialog("Enter creator name: ");

        return new Project(name, creator);
    }

    Package getPackage() {
        String name = null;
        while (name == null)
            name = JOptionPane.showInputDialog("Enter name: ");
        return new Package(name);
    }

    public JPopupMenu getMenuForTreeNode(JPopupMenu menu, Object treeNode) {
        if (menu == null) menu = new JPopupMenu("Menu:");
        menu.removeAll();

        CustomJTreeNode node = (CustomJTreeNode) treeNode;

        if (treeNode instanceof Package) {
            menu.add(getJMenuItem("Add Diagram", node, this::getDiagram, true));
            menu.add(getJMenuItem("Add Package", node, this::getPackage, true));
            menu.add(getJMenuItem("Delete Package", node, null, false));
        } else if (treeNode instanceof Project) {
            menu.add(getJMenuItem("Add Diagram", node, this::getDiagram, true));
            menu.add(getJMenuItem("Add Package", node, this::getPackage, true));
            menu.add(getJMenuItem("Delete Project", node, null, false));
        } else if (treeNode instanceof CustomFolder) {
            menu.add(getJMenuItem("Add Project", node, this::getProject, true));
            menu.add(getJMenuItem("Add File", node, this::getCustomFile, true));
            menu.add(getJMenuItem("Add Folder", node, this::getCustomFolder, true));
            menu.add(getJMenuItem("Delete Folder", node, null, false));
        } else if (treeNode instanceof CustomFile) {
            menu.add(getJMenuItem("Delete File", node, null, false));
        } else if (treeNode instanceof Diagram) {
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
