package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.Dependency;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Line2D;

/** Draws a dependency: a dashed line with an open arrow. */
class DependencyPainter extends ConnectionPainter {

    private static final Shape ARROW = path(false, -13, -6, 0, 0, -13, 6);

    DependencyPainter(Dependency dependency, DiagramScene scene) {
        super(dependency, scene);
    }

    @Override
    protected boolean isDashed() {
        return true;
    }

    @Override
    protected void paintEnds(Graphics2D g, Line2D first, Line2D last) {
        g.draw(atEnd(last, ARROW));
    }
}
