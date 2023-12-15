package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.Tree.CTreeItem;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellEditor;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.EventObject;

public class CTreeCellEditor extends DefaultTreeCellEditor implements ActionListener {

    private Object clicked = null;
    private JTextField change = null;

    public CTreeCellEditor(JTree tree, DefaultTreeCellRenderer renderer) {
        super(tree, renderer);
    }

    @Override
    public Component getTreeCellEditorComponent(JTree arg0, Object arg1, boolean arg2, boolean arg3, boolean arg4, int arg5) {
        clicked = arg1;
        change = new JTextField(arg1.toString());
        change.addActionListener(this);
        return change;
    }

    public boolean isCellEditable(EventObject arg0) {
        if (arg0 instanceof MouseEvent)
            return ((MouseEvent) arg0).getClickCount() == 3;
        return false;
    }

    public void actionPerformed(ActionEvent e) {
        if (!(clicked instanceof CTreeItem)) {
            return;
        }

        if (((CTreeItem) clicked).getNode() instanceof DiagramElement) {
            Utils.publishActionImpossible("Renaming for diagram elements must be done thru Edit button");
            return;
        }

        ApplicationFramework.treeModel.getObject().setName(((CTreeItem) clicked).getNode(), e.getActionCommand());
    }
}
