package ClassyCrafT.gui.swing.Tree;

import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.model.Project_Explorer.*;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;

public class CTreeCellRenderer extends DefaultTreeCellRenderer {

    private final Color textSelectionColor = Color.BLUE;
    protected boolean selected;
    protected boolean hasFocus;
    private boolean isDropCell;

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {

        String stringValue = tree.convertValueToText(value, selected, expanded, leaf, row, hasFocus);

        this.hasFocus = hasFocus;
        this.selected = selected;
        setText(stringValue);

        int size = 32;

        Color fg;
        isDropCell = false;

        JTree.DropLocation dropLocation = tree.getDropLocation();
        if (dropLocation != null
                && dropLocation.getChildIndex() == -1
                && tree.getRowForPath(dropLocation.getPath()) == row) {

            Color col = Color.BLUE;
            if (col != null) {
                fg = col;
            } else {
                fg = textSelectionColor;
            }

            isDropCell = true;
        } else if (selected) {
            fg = textSelectionColor;
        } else {
            fg = null;
        }

        setForeground(fg);

        CTreeItem item = (CTreeItem) value;
        CTreeNode node = item.getNode();

        Icon icon = null;
        if (node instanceof CDiagram) {
            icon = Utils.getAndScale("/images/flow-chart.png", size, size);
        } else if (node instanceof CPackage) {
            icon = Utils.getAndScale("/images/box.png", size, size);
        } else if (node instanceof CProject) {
            icon = Utils.getAndScale("/images/project.png", size, size);
        } else if (node instanceof ProjectExplorer) {
            icon = Utils.getAndScale("/images/folder.png", size, size);
        } else if (node instanceof Klasa) {
            icon = Utils.getAndScale("/images/c.png", size / 2, size / 2);
        } else if (node instanceof Interfejs) {
            icon = Utils.getAndScale("/images/i.png", size / 2, size / 2);
        } else if (node instanceof Enum) {
            icon = Utils.getAndScale("/images/e.png", size / 2, size / 2);
        } else if (node instanceof Connection) {
            icon = Utils.getAndScale("/images/link.png", size / 2, size / 2);
        }

        if (!tree.isEnabled()) {
            setEnabled(false);
            LookAndFeel laf = UIManager.getLookAndFeel();
            Icon disabledIcon = laf.getDisabledIcon(tree, icon);
            if (disabledIcon != null) icon = disabledIcon;
            setDisabledIcon(icon);
        } else {
            setEnabled(true);
            setIcon(icon);
        }
        setComponentOrientation(tree.getComponentOrientation());
        return this;
    }
}
