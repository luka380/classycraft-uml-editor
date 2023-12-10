package ClassyCrafT.gui.swing.Tree;

import ClassyCrafT.gui.swing.controller.CTreeCellEditor;
import ClassyCrafT.gui.swing.controller.CTreeController;
import ClassyCrafT.gui.swing.model.Project_Explorer.CPackage;

import javax.swing.*;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseEvent;

public class CTreeView extends JTree {

    private final CTreeController controller;

    public CTreeView(CTreeModel model, CTreeController viewController) {
        super(new CTreeModel(new CTreeItem(new CPackage("root"))));

        controller = viewController;
        this.setModel(model);
        this.setCellRenderer(new CTreeCellRenderer());
        this.showsRootHandles = false;
        this.setDragEnabled(true);
        this.setComponentPopupMenu(controller.getMenuForTreeNode(null, ((CTreeItem) this.treeModel.getRoot()).getNode()));
        this.setEditable(true);
        this.setCellEditor(new CTreeCellEditor(this, new CTreeCellRenderer()));
        controller.updateTree((p) -> updateUI());
    }


    @Override
    public String convertValueToText(Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        return ((CTreeItem) value).getNode().getName();
    }

    @Override
    public Point getPopupLocation(MouseEvent e) {
        if (e == null) return new Point(0, 0);
        TreePath path = getClosestPathForLocation(e.getX(), e.getY());
        CTreeItem selected = path != null ? (CTreeItem) path.getLastPathComponent() : null;
        if (selected != null) {
            setComponentPopupMenu(controller.getMenuForTreeNode(getComponentPopupMenu(), selected.getNode()));
            setSelectionPath(path);
        }
        return e.getPoint();
    }
}
