package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gives elements the values of edited copies. The elements themselves stay the same objects, so
 * their connections follow both ways.
 */
public class EditElementsCommand extends AbstractCommand {

    private final Map<DiagramElement, DiagramElement> before = new LinkedHashMap<>();
    private final Map<DiagramElement, DiagramElement> after;

    /** @param edits the new values for each element */
    public EditElementsCommand(String description, Diagram diagram, Map<DiagramElement, DiagramElement> edits) {
        super(description, diagram.getProject().orElseThrow(), diagram);
        after = new LinkedHashMap<>(edits);
        edits.keySet().forEach(element -> before.put(element, element.copy()));
    }

    @Override
    public void execute() {
        after.forEach(DiagramElement::restore);
    }

    @Override
    public void undo() {
        before.forEach(DiagramElement::restore);
    }
}
