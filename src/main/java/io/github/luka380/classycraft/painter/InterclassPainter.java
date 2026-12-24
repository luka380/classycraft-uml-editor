package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.ClassContent;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.LineMetrics;
import java.awt.font.TextAttribute;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Draws a box with a heading and compartments. Template method pattern: the subclasses only say
 * which lines of text the box contains.
 */
public abstract class InterclassPainter extends ElementPainter {

    private static final double PADDING = 8;
    private static final double MIN_WIDTH = 90;
    private static final double CORNER = 8;
    private static final double HANDLE = 9;
    private static final Color SELECTION = new Color(0x2563EB);

    /** One line of text in the box. */
    protected record Line(String text, int fontStyle, boolean underlined) {

        Line(String text) {
            this(text, Font.PLAIN, false);
        }

        /** UML writes abstract members in italics and underlines static ones. */
        static Line of(ClassContent content) {
            return new Line(content.toString(), content.isAbstract() ? Font.ITALIC : Font.PLAIN, content.isStatic());
        }
    }

    private final Interclass interclass;
    private Rectangle2D bounds;

    protected InterclassPainter(Interclass interclass) {
        super(interclass);
        this.interclass = interclass;
    }

    /** The word between «» above the name, or empty. */
    protected abstract String stereotype();

    protected abstract List<List<Line>> compartments();

    protected int nameStyle() {
        return Font.BOLD;
    }

    private List<Line> heading() {
        List<Line> heading = new ArrayList<>();
        if (!stereotype().isEmpty()) {
            heading.add(new Line("«" + stereotype() + "»"));
        }
        heading.add(new Line(interclass.getDisplayName(), nameStyle(), false));
        return heading;
    }

    /** The box before it is rotated. It is always large enough for its text. */
    public Rectangle2D getBounds() {
        if (bounds == null) {
            double width = MIN_WIDTH;
            double height = PADDING * 2 + heading().size() * lineHeight();
            List<Line> all = new ArrayList<>(heading());
            for (List<Line> compartment : compartments()) {
                height += PADDING + compartment.size() * lineHeight();
                all.addAll(compartment);
            }
            for (Line line : all) {
                width = Math.max(width, widthOf(line) + PADDING * 2);
            }
            bounds = new Rectangle2D.Double(interclass.getPosition().x(), interclass.getPosition().y(),
                    Math.ceil(Math.max(width, interclass.getSize().width())),
                    Math.ceil(Math.max(height, interclass.getSize().height())));
        }
        return (Rectangle2D) bounds.clone();
    }

    private double widthOf(Line line) {
        return line.text().isEmpty() ? 0
                : font(line.fontStyle()).getStringBounds(line.text(), FONT_CONTEXT).getWidth();
    }

    private LineMetrics metrics() {
        return font(Font.PLAIN).getLineMetrics("Ág", FONT_CONTEXT);
    }

    private double lineHeight() {
        return Math.ceil(metrics().getAscent() + metrics().getDescent()) + 2;
    }

    private AffineTransform rotation() {
        Rectangle2D box = getBounds();
        return AffineTransform.getRotateInstance(Math.toRadians(interclass.getRotation()),
                box.getCenterX(), box.getCenterY());
    }

    @Override
    public Shape getShape() {
        return rotation().createTransformedShape(getBounds());
    }

    @Override
    public Rectangle2D getPaintedBounds() {
        int width = interclass.getStyle().lineWidth();
        Rectangle2D area = getShape().getBounds2D();
        area.setRect(area.getX() - width, area.getY() - width, area.getWidth() + 2 * width,
                area.getHeight() + 2 * width);
        return area;
    }

    @Override
    public boolean contains(Point2D point) {
        return getShape().contains(point);
    }

    @Override
    public boolean intersects(Rectangle2D area) {
        return getShape().intersects(area);
    }

    @Override
    public void paint(Graphics2D g) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.transform(rotation());
        Rectangle2D box = getBounds();
        Shape outline = new RoundRectangle2D.Double(box.getX(), box.getY(), box.getWidth(), box.getHeight(),
                CORNER, CORNER);
        copy.setColor(fillColor());
        copy.fill(outline);
        copy.setColor(lineColor());
        copy.setStroke(solidLine());
        copy.draw(outline);
        double y = box.getY() + PADDING;
        for (Line line : heading()) {
            paintLine(copy, line, box.getCenterX() - widthOf(line) / 2, y);
            y += lineHeight();
        }
        y += PADDING / 2;
        for (List<Line> compartment : compartments()) {
            copy.draw(new Line2D.Double(box.getX(), y, box.getMaxX(), y));
            y += PADDING / 2;
            for (Line line : compartment) {
                paintLine(copy, line, box.getX() + PADDING, y);
                y += lineHeight();
            }
            y += PADDING / 2;
        }
        copy.dispose();
    }

    private void paintLine(Graphics2D g, Line line, double x, double top) {
        Font font = font(line.fontStyle());
        g.setFont(line.underlined()
                ? font.deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)) : font);
        g.drawString(line.text(), (float) x, (float) (top + metrics().getAscent()));
    }

    @Override
    public void paintSelection(Graphics2D g) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.setColor(SELECTION);
        copy.setStroke(new BasicStroke(interclass.getStyle().lineWidth() + 1.5f));
        copy.draw(getShape());
        copy.dispose();
    }

    /** The small square in the corner that changes the size of the box. */
    public Shape getResizeHandle() {
        Rectangle2D box = getBounds();
        return rotation().createTransformedShape(new Rectangle2D.Double(
                box.getMaxX() - HANDLE / 2, box.getMaxY() - HANDLE / 2, HANDLE, HANDLE));
    }

    public void paintResizeHandle(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fill(getResizeHandle());
        g.setColor(SELECTION);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(getResizeHandle());
    }

    /** Turns a point in the diagram into the size the box needs to reach it with its corner. */
    public Point2D toLocalSize(Point2D point) {
        Rectangle2D box = getBounds();
        Point2D local = AffineTransform.getRotateInstance(-Math.toRadians(interclass.getRotation()),
                box.getCenterX(), box.getCenterY()).transform(point, null);
        return new Point2D.Double(local.getX() - box.getX(), local.getY() - box.getY());
    }
}
