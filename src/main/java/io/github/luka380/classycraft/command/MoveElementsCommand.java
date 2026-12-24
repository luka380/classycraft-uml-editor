package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Position;
import java.util.LinkedHashMap;
import java.util.Map;

/** Moves elements to new positions. Used for dragging, aligning and arranging. */
public class MoveElementsCommand extends AbstractCommand {

    private final Map<Interclass, Position> before;
    private final Map<Interclass, Position> after;

    public MoveElementsCommand(String description, Diagram diagram, Map<Interclass, Position> before,
                               Map<Interclass, Position> after) {
        super(description, diagram.getProject().orElseThrow(), diagram);
        this.before = new LinkedHashMap<>(before);
        this.after = new LinkedHashMap<>(after);
    }

    @Override
    public void execute() {
        after.forEach(Interclass::setPosition);
    }

    @Override
    public void undo() {
        before.forEach(Interclass::setPosition);
    }
}
