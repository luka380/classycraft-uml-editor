package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Removes nodes from their parent and remembers the place of each one. */
public class RemoveNodesCommand extends AbstractCommand {

    /** A node and its index before anything was removed. */
    private record Placed(ClassyNode node, int index) {
    }

    private final ClassyNodeComposite parent;
    private final List<Placed> placed = new ArrayList<>();

    public RemoveNodesCommand(String description, ClassyNodeComposite parent,
                              Collection<? extends ClassyNode> nodes) {
        super(description, nodes.iterator().next().getProject().orElseThrow(), parent);
        this.parent = parent;
        List<ClassyNode> children = parent.getChildren();
        for (int i = 0; i < children.size(); i++) {
            if (nodes.contains(children.get(i))) {
                placed.add(new Placed(children.get(i), i));
            }
        }
    }

    /** Removes elements together with the connections that would lose an end. */
    public static RemoveNodesCommand forElements(String description, Diagram diagram,
                                                 Collection<DiagramElement> elements) {
        Set<ClassyNode> all = new LinkedHashSet<>(elements);
        all.addAll(diagram.getConnectionsOf(elements));
        return new RemoveNodesCommand(description, diagram, all);
    }

    @Override
    public void execute() {
        placed.reversed().forEach(p -> parent.removeChild(p.node()));
    }

    @Override
    public void undo() {
        placed.forEach(p -> parent.addChild(p.node(), p.index()));
    }
}
