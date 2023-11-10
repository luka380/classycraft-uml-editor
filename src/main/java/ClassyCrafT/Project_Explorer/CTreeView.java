package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.gui.swing.controller.CTreeCellEditor;
import ClassyCrafT.gui.swing.controller.CTreeViewController;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;

public class CTreeView extends JTree {

    private CTreeViewController controller;

    public CTreeView(CTreeModel model, CTreeViewController viewController) {
        super(new CTreeModel(new CTreeItem(new CPackage("root"))));
        if(viewController == null)
            controller = new CTreeViewController(this);
        this.setModel(model);
        this.setCellRenderer(new CTreeCellRenderer());
        this.showsRootHandles = false;
        this.setDragEnabled(true);
        this.setComponentPopupMenu(controller.getMenuForTreeNode(null, this.treeModel.getRoot()));
        this.setEditable(true);
        this.setCellEditor(new CTreeCellEditor(this, new CTreeCellRenderer()));
        controller.updateTree((p)->updateUI());

        init();
    }


    @Override
    public String convertValueToText(Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
        return ((CTreeItem) value).getNode().name;
    }

    @Override
    public Point getPopupLocation(MouseEvent e) {
        if (e == null) return new Point(0, 0);
        TreePath path = getClosestPathForLocation(e.getX(), e.getY());
        Object selected = path != null ? path.getLastPathComponent() : null;
        setComponentPopupMenu(controller.getMenuForTreeNode(getComponentPopupMenu(), selected));
        setSelectionPath(path);
        return e.getPoint();
    }

    private void init() {
        this.addTreeExpansionListener(controller.getExpandListener());
    }
}
