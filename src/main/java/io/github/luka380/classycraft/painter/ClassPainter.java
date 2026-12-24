package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.UmlClass;
import java.awt.Font;
import java.util.List;
import java.util.stream.Stream;

/** Draws a class: name, attributes, then constructors and methods. */
class ClassPainter extends InterclassPainter {

    private final UmlClass umlClass;

    ClassPainter(UmlClass umlClass) {
        super(umlClass);
        this.umlClass = umlClass;
    }

    @Override
    protected String stereotype() {
        return "";
    }

    @Override
    protected int nameStyle() {
        return umlClass.isAbstractClass() ? Font.BOLD | Font.ITALIC : Font.BOLD;
    }

    @Override
    protected List<List<Line>> compartments() {
        return List.of(
                umlClass.getAttributes().stream().map(Line::of).toList(),
                Stream.concat(umlClass.getConstructors().stream(), umlClass.getMethods().stream())
                        .map(Line::of).toList());
    }
}
