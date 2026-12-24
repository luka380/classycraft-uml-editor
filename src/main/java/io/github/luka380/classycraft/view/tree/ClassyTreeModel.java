package io.github.luka380.classycraft.view.tree;

import io.github.luka380.classycraft.repository.ClassyNode;
import java.util.function.BiConsumer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

/** Passes a name that was typed into the tree on to the controller. */
class ClassyTreeModel extends DefaultTreeModel {

    private final BiConsumer<ClassyNode, String> rename;

    ClassyTreeModel(ClassyTreeItem root, BiConsumer<ClassyNode, String> rename) {
        super(root);
        this.rename = rename;
    }

    @Override
    public void valueForPathChanged(TreePath path, Object newValue) {
        rename.accept(((ClassyTreeItem) path.getLastPathComponent()).getNode(), newValue.toString());
    }
}
