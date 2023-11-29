package ClassyCrafT.Project_Explorer;

import ClassyCrafT.gui.swing.controller.CTreeCellEditor;
import ClassyCrafT.gui.swing.controller.CTreeController;

import javax.swing.*;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseEvent;

public class CTreeView extends JTree {

    private CTreeController controller;

    public CTreeView(CTreeModel model, CTreeController viewController) {
        super(new CTreeModel(new CTreeItem(new CPackage("root"))));

        controller = new CTreeController(model);
        //TODO in notifications dont work you need to managed replacing model and updating controller model
        this.setModel(model);
        this.setCellRenderer(new CTreeCellRenderer());
        this.showsRootHandles = false;
        this.setDragEnabled(true);
        this.setComponentPopupMenu(controller.getMenuForTreeNode(null, this.treeModel.getRoot()));
        this.setEditable(true);
        this.setCellEditor(new CTreeCellEditor(this, new CTreeCellRenderer()));
        controller.updateTree((p) -> updateUI());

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
