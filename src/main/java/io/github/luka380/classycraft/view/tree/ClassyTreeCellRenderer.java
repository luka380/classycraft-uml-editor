package io.github.luka380.classycraft.view.tree;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.view.Icons;
import java.awt.Component;
import javax.swing.JTree;
import javax.swing.tree.DefaultTreeCellRenderer;

/** Shows every node with the icon of its kind. */
class ClassyTreeCellRenderer extends DefaultTreeCellRenderer {

    private static final int SIZE = 18;

    ClassyTreeCellRenderer() {
        putClientProperty("html.disable", Boolean.TRUE);
    }

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean isSelected, boolean expanded,
                                                  boolean leaf, int row, boolean focused) {
        super.getTreeCellRendererComponent(tree, value, isSelected, expanded, leaf, row, focused);
        setIcon(iconOf(((ClassyTreeItem) value).getNode()).icon(SIZE));
        return this;
    }

    private static Icons iconOf(ClassyNode node) {
        return switch (node) {
            case Project project -> Icons.PROJECT;
            case PackageNode packageNode -> Icons.PACKAGE;
            case Diagram diagram -> Icons.DIAGRAM;
            case Interclass box -> Icons.valueOf(box.getType().name());
            case Connection connection -> Icons.valueOf(connection.getType().name());
            default -> Icons.EXPLORER;
        };
    }
}
