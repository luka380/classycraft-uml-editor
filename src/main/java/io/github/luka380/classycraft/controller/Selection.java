package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.observer.Publisher;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The selected elements of one open diagram. It belongs to the view and is never saved. */
public class Selection extends Publisher<Selection> {

    private final Set<DiagramElement> elements = new LinkedHashSet<>();

    public Set<DiagramElement> getElements() {
        return Collections.unmodifiableSet(elements);
    }

    public List<Interclass> getInterclasses() {
        return elements.stream().filter(Interclass.class::isInstance).map(Interclass.class::cast).toList();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public boolean contains(DiagramElement element) {
        return elements.contains(element);
    }

    public void set(Collection<? extends DiagramElement> newElements) {
        elements.clear();
        elements.addAll(newElements);
        publish(this);
    }

    public void clear() {
        set(List.of());
    }

    public void add(Collection<? extends DiagramElement> added) {
        elements.addAll(added);
        publish(this);
    }

    /** Selects the element, or takes it out if it was selected. */
    public void toggle(DiagramElement element) {
        if (!elements.remove(element)) {
            elements.add(element);
        }
        publish(this);
    }

    public void remove(ClassyNode element) {
        if (elements.removeIf(e -> e == element)) {
            publish(this);
        }
    }
}
