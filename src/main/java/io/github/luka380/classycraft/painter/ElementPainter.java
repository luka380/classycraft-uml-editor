package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/** Draws one element and knows where it is. */
public abstract class ElementPainter {

    /** The same measure for screen, picture and paper, so that a diagram looks the same everywhere. */
    static final FontRenderContext FONT_CONTEXT = new FontRenderContext(null, true, true);

    private final DiagramElement element;

    protected ElementPainter(DiagramElement element) {
        this.element = element;
    }

    public DiagramElement getElement() {
        return element;
    }

    public abstract void paint(Graphics2D g);

    /** Draws the mark of a selected element. */
    public abstract void paintSelection(Graphics2D g);

    /** The outline that lassos and connections see. */
    public abstract Shape getShape();

    /** The area that is painted, including labels. */
    public abstract Rectangle2D getPaintedBounds();

    public abstract boolean contains(Point2D point);

    public abstract boolean intersects(Rectangle2D area);

    protected Color lineColor() {
        return new Color(element.getStyle().lineColor());
    }

    protected Color fillColor() {
        return new Color(element.getStyle().fillColor());
    }

    protected BasicStroke solidLine() {
        return new BasicStroke(element.getStyle().lineWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    protected BasicStroke dashedLine() {
        int width = element.getStyle().lineWidth();
        return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f,
                new float[] {6f + width, 4f + width}, 0f);
    }

    protected Font font(int fontStyle) {
        ElementStyle style = element.getStyle();
        return new Font(style.fontFamily(), fontStyle, style.fontSize());
    }
}
