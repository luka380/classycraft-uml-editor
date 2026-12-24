package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.UmlEnum;
import java.util.List;

/** Draws an enum with its values. */
class EnumPainter extends InterclassPainter {

    private final UmlEnum umlEnum;

    EnumPainter(UmlEnum umlEnum) {
        super(umlEnum);
        this.umlEnum = umlEnum;
    }

    @Override
    protected String stereotype() {
        return "enumeration";
    }

    @Override
    protected List<List<Line>> compartments() {
        return List.of(umlEnum.getValues().stream().map(Line::new).toList());
    }
}
