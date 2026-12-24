package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Dependency;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Generalization;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;

/** Chooses the painter for an element. The model itself knows nothing about drawing. */
final class PainterFactory {

    private PainterFactory() {
    }

    static ElementPainter create(DiagramElement element, DiagramScene scene) {
        return switch (element) {
            case UmlClass umlClass -> new ClassPainter(umlClass);
            case UmlInterface umlInterface -> new InterfacePainter(umlInterface);
            case UmlEnum umlEnum -> new EnumPainter(umlEnum);
            case Association association -> new AssociationPainter(association, scene);
            case Dependency dependency -> new DependencyPainter(dependency, scene);
            case Generalization generalization -> new GeneralizationPainter(generalization, scene);
            default -> throw new IllegalArgumentException("No painter for " + element.getKind());
        };
    }
}
