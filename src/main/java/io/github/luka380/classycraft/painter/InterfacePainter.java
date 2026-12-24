package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.UmlInterface;
import java.util.List;

/** Draws an interface with its methods. */
class InterfacePainter extends InterclassPainter {

    private final UmlInterface umlInterface;

    InterfacePainter(UmlInterface umlInterface) {
        super(umlInterface);
        this.umlInterface = umlInterface;
    }

    @Override
    protected String stereotype() {
        return "interface";
    }

    @Override
    protected List<List<Line>> compartments() {
        return List.of(umlInterface.getMethods().stream().map(Line::of).toList());
    }
}
