package io.github.luka380.classycraft.view.tree;

import java.awt.Component;
import javax.swing.JTree;
import javax.swing.tree.DefaultTreeCellEditor;

/** Lets the user type a new name into the tree. Only the name is edited, not the star or the ends. */
class ClassyTreeCellEditor extends DefaultTreeCellEditor {

    ClassyTreeCellEditor(JTree tree, ClassyTreeCellRenderer renderer) {
        super(tree, renderer);
    }

    @Override
    public Component getTreeCellEditorComponent(JTree tree, Object value, boolean isSelected, boolean expanded,
                                                boolean leaf, int row) {
        String name = ((ClassyTreeItem) value).getNode().getName();
        Component editor = super.getTreeCellEditorComponent(tree, name, isSelected, expanded, leaf, row);
        editingIcon = null;
        return editor;
    }
}
