package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Copies boxes together with the connections between them. */
final class ElementCopier {

    private ElementCopier() {
    }

    /** The boxes come first. A connection is only copied if both of its ends are. */
    static List<DiagramElement> copy(Collection<? extends DiagramElement> elements) {
        Map<Interclass, Interclass> boxes = new LinkedHashMap<>();
        for (DiagramElement element : elements) {
            if (element instanceof Interclass box) {
                boxes.put(box, box.copy());
            }
        }
        List<DiagramElement> copies = new ArrayList<>(boxes.values());
        for (DiagramElement element : elements) {
            if (element instanceof Connection connection && boxes.containsKey(connection.getFrom())
                    && boxes.containsKey(connection.getTo())) {
                Connection copy = connection.copy();
                copy.setEnds(boxes.get(connection.getFrom()), boxes.get(connection.getTo()));
                copies.add(copy);
            }
        }
        return copies;
    }

    /** The given boxes and every connection between two of them. */
    static List<DiagramElement> withInnerConnections(Diagram diagram, Collection<DiagramElement> elements) {
        List<DiagramElement> all = new ArrayList<>(elements.stream().filter(Interclass.class::isInstance).toList());
        all.addAll(diagram.getConnections().stream()
                .filter(c -> elements.contains(c.getFrom()) && elements.contains(c.getTo())).toList());
        return all;
    }

    /** Moves new boxes and gives them names that are free in the diagram they will be added to. */
    static void prepareFor(Diagram diagram, List<DiagramElement> copies, int dx, int dy) {
        Set<String> used = new HashSet<>();
        for (DiagramElement copy : copies) {
            if (copy instanceof Interclass box) {
                box.setName(diagram.findFreeName(box.getName(), used));
                used.add(box.getName());
                box.setPosition(box.getPosition().plus(dx, dy));
            }
        }
    }
}
