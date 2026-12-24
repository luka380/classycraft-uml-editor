package io.github.luka380.classycraft.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.TextLayout;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/** Draws an icon on a grid of 24 by 24. Every method returns the pen, so that calls can be chained. */
final class IconPen {

    static final Color INK = new Color(0x374151);

    private static final double CENTER = 12;

    private final Graphics2D g;
    private Color ink = INK;

    IconPen(Graphics2D g) {
        this.g = g;
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    IconPen ink(Color color) {
        ink = color;
        return this;
    }

    IconPen draw(Shape shape) {
        g.setColor(ink);
        g.draw(shape);
        return this;
    }

    IconPen fill(Shape shape, Color color) {
        g.setColor(color);
        g.fill(shape);
        return this;
    }

    /** @param points x and y of the first point, then of the second, and so on */
    IconPen line(double... points) {
        return draw(path(points));
    }

    IconPen letter(String letter, Color color) {
        fill(new Ellipse2D.Double(1.5, 1.5, 21, 21), color);
        ink(Color.WHITE);
        return text(letter, 15);
    }

    IconPen text(String text, int size) {
        TextLayout layout = new TextLayout(text, new Font(Font.SANS_SERIF, Font.BOLD, size),
                g.getFontRenderContext());
        Rectangle2D bounds = layout.getBounds();
        g.setColor(ink);
        layout.draw(g, (float) (CENTER - bounds.getCenterX()), (float) (CENTER - bounds.getCenterY()));
        return this;
    }

    IconPen magnifier() {
        return draw(new Ellipse2D.Double(3.5, 3.5, 13, 13)).line(15, 15, 20.5, 20.5);
    }

    static Path2D path(double... points) {
        Path2D path = new Path2D.Double();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            path.lineTo(points[i], points[i + 1]);
        }
        return path;
    }
}
