package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Line2D;

/** Draws aggregation and composition: a diamond at the class that holds the other one. */
class AssociationPainter extends ConnectionPainter {

    private static final Shape DIAMOND = path(true, 0, 0, -10, -6, -20, 0, -10, 6);
    private static final Shape ARROW = path(false, -11, -5, 0, 0, -11, 5);

    private final boolean filled;

    AssociationPainter(Association association, DiagramScene scene) {
        super(association, scene);
        filled = association.getType() == ConnectionType.COMPOSITION;
    }

    @Override
    protected void paintEnds(Graphics2D g, Line2D first, Line2D last) {
        Shape diamond = atEnd(new Line2D.Double(first.getP2(), first.getP1()), DIAMOND);
        paintFilled(g, diamond, filled ? lineColor() : Color.WHITE);
        g.draw(atEnd(last, ARROW));
    }
}
