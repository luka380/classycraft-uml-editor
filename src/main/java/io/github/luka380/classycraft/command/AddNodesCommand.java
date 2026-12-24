package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Project;
import java.util.List;

/** Adds nodes to a parent: a package to a project, or elements to a diagram. */
public class AddNodesCommand extends AbstractCommand {

    private final ClassyNodeComposite parent;
    private final List<ClassyNode> nodes;
    private final int index;

    public AddNodesCommand(String description, ClassyNodeComposite parent, List<? extends ClassyNode> nodes) {
        super(description, projectOf(parent, nodes), parent);
        this.parent = parent;
        this.nodes = List.copyOf(nodes);
        this.index = parent.getChildren().size();
    }

    private static Project projectOf(ClassyNodeComposite parent, List<? extends ClassyNode> nodes) {
        return parent.getProject().orElseGet(() -> (Project) nodes.getFirst());
    }

    @Override
    public void execute() {
        int added = 0;
        try {
            for (ClassyNode node : nodes) {
                parent.addChild(node, index + added);
                added++;
            }
        } catch (RuntimeException e) {
            nodes.subList(0, added).reversed().forEach(parent::removeChild);
            throw e;
        }
    }

    @Override
    public void undo() {
        nodes.reversed().forEach(parent::removeChild);
    }
}
