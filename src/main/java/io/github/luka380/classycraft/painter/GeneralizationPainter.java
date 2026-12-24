package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.Generalization;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Line2D;

/** Draws inheritance: a hollow triangle at the parent, with a dashed line if an interface is implemented. */
class GeneralizationPainter extends ConnectionPainter {

    private static final Shape TRIANGLE = path(true, 0, 0, -15, -8, -15, 8);

    private final Generalization generalization;

    GeneralizationPainter(Generalization generalization, DiagramScene scene) {
        super(generalization, scene);
        this.generalization = generalization;
    }

    @Override
    protected boolean isDashed() {
        return generalization.getFrom().getType() != generalization.getTo().getType();
    }

    @Override
    protected void paintEnds(Graphics2D g, Line2D first, Line2D last) {
        paintFilled(g, atEnd(last, TRIANGLE), Color.WHITE);
    }
}
