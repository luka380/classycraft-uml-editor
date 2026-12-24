package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Connection;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws a line between two boxes, with labels. The subclasses add the ends that UML has for each
 * type of connection. The line is worked out from the boxes every time, so it always follows them.
 */
public abstract class ConnectionPainter extends ElementPainter {

    private static final double CLICK_DISTANCE = 6;
    private static final double GAP_BETWEEN_PARALLELS = 18;
    private static final double LOOP = 28;
    private static final double LABEL_GAP = 3;
    /** The length of an arrow or a diamond, with some space. */
    private static final double END_LENGTH = 16;
    private static final Color SELECTION = new Color(0x2563EB);

    /** A label and the point where its text starts. */
    private record Label(String text, double x, double y) {
    }

    private final Connection connection;
    private final DiagramScene scene;

    protected ConnectionPainter(Connection connection, DiagramScene scene) {
        super(connection);
        this.connection = connection;
        this.scene = scene;
    }

    /** Draws arrows or diamonds. The colour and the line are already set. */
    protected abstract void paintEnds(Graphics2D g, Line2D first, Line2D last);

    protected boolean isDashed() {
        return false;
    }

    /** The corners of the line, from the border of the first box to the border of the second. */
    private List<Point2D> points() {
        Shape from = scene.painterOf(connection.getFrom()).getShape();
        if (connection.getFrom() == connection.getTo()) {
            return loop(from.getBounds2D());
        }
        Shape to = scene.painterOf(connection.getTo()).getShape();
        Rectangle2D a = from.getBounds2D();
        Rectangle2D b = to.getBounds2D();
        Point2D start = new Point2D.Double(a.getCenterX(), a.getCenterY());
        Point2D end = new Point2D.Double(b.getCenterX(), b.getCenterY());
        double length = start.distance(end);
        double shift = scene.parallelPosition(connection) * GAP_BETWEEN_PARALLELS;
        if (length > 0 && shift != 0) {
            double dx = -(end.getY() - start.getY()) / length * shift;
            double dy = (end.getX() - start.getX()) / length * shift;
            start.setLocation(start.getX() + dx, start.getY() + dy);
            end.setLocation(end.getX() + dx, end.getY() + dy);
        }
        return List.of(border(from, start, end), border(to, end, start));
    }

    private List<Point2D> loop(Rectangle2D box) {
        double offset = LOOP + scene.parallelPosition(connection) * GAP_BETWEEN_PARALLELS;
        double right = box.getMaxX();
        double top = box.getY();
        return List.of(new Point2D.Double(right, top + offset / 2 + 6),
                new Point2D.Double(right + offset, top + offset / 2 + 6),
                new Point2D.Double(right + offset, top - offset),
                new Point2D.Double(right - offset, top - offset),
                new Point2D.Double(right - offset, top));
    }

    /** Where the line from inside a box to a point outside crosses the border of the box. */
    static Point2D border(Shape box, Point2D inside, Point2D outside) {
        if (!box.contains(inside) || box.contains(outside)) {
            return inside;
        }
        double low = 0;
        double high = 1;
        for (int i = 0; i < 24; i++) {
            double middle = (low + high) / 2;
            if (box.contains(between(inside, outside, middle))) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return between(inside, outside, high);
    }

    private static Point2D between(Point2D a, Point2D b, double part) {
        return new Point2D.Double(a.getX() + (b.getX() - a.getX()) * part, a.getY() + (b.getY() - a.getY()) * part);
    }

    private static List<Line2D> segments(List<Point2D> points) {
        List<Line2D> lines = new ArrayList<>();
        for (int i = 1; i < points.size(); i++) {
            lines.add(new Line2D.Double(points.get(i - 1), points.get(i)));
        }
        return lines;
    }

    @Override
    public Shape getShape() {
        Path2D path = new Path2D.Double();
        List<Point2D> points = points();
        path.moveTo(points.getFirst().getX(), points.getFirst().getY());
        points.stream().skip(1).forEach(p -> path.lineTo(p.getX(), p.getY()));
        return path;
    }

    @Override
    public Rectangle2D getPaintedBounds() {
        List<Point2D> points = points();
        Rectangle2D area = new Rectangle2D.Double(points.getFirst().getX(), points.getFirst().getY(), 0, 0);
        points.forEach(area::add);
        double space = 10 + connection.getStyle().lineWidth();
        area.setRect(area.getX() - space, area.getY() - space, area.getWidth() + 2 * space,
                area.getHeight() + 2 * space);
        for (Label label : labels(points)) {
            Rectangle2D text = font(Font.PLAIN).getStringBounds(label.text(), FONT_CONTEXT);
            area.add(new Rectangle2D.Double(label.x(), label.y() + text.getY(), text.getWidth(), text.getHeight()));
        }
        return area;
    }

    @Override
    public boolean contains(Point2D point) {
        double reach = CLICK_DISTANCE + connection.getStyle().lineWidth() / 2.0;
        return segments(points()).stream().anyMatch(s -> s.ptSegDist(point) <= reach);
    }

    @Override
    public boolean intersects(Rectangle2D area) {
        return segments(points()).stream().anyMatch(area::intersectsLine);
    }

    @Override
    public void paint(Graphics2D g) {
        Graphics2D copy = (Graphics2D) g.create();
        List<Point2D> points = points();
        List<Line2D> lines = segments(points);
        copy.setColor(lineColor());
        copy.setStroke(isDashed() ? dashedLine() : solidLine());
        copy.draw(getShape());
        copy.setStroke(solidLine());
        paintEnds(copy, lines.getFirst(), lines.getLast());
        copy.setColor(lineColor());
        copy.setFont(font(Font.PLAIN));
        labels(points).forEach(l -> copy.drawString(l.text(), (float) l.x(), (float) l.y()));
        copy.dispose();
    }

    private List<Label> labels(List<Point2D> points) {
        List<Label> labels = new ArrayList<>();
        List<Line2D> lines = segments(points);
        if (!connection.getName().isEmpty()) {
            Line2D middle = lines.get(lines.size() / 2);
            labels.add(beside(middle, connection.getName(), true, false));
        }
        if (connection instanceof Association association) {
            String text = association.getAttributeVisibility().getSymbol() + " " + association.getAttributeName()
                    + "  " + association.getMultiplicity().getSymbol();
            labels.add(beside(lines.getLast(), text, false, true));
        }
        return labels;
    }

    /**
     * Puts a text next to a line without touching it, whatever direction the line has.
     *
     * @param inMiddle in the middle of the line instead of near its end
     * @param above    above the line, or to the right of a vertical one, instead of the other side
     */
    private Label beside(Line2D line, String text, boolean inMiddle, boolean above) {
        Rectangle2D size = font(Font.PLAIN).getStringBounds(text, FONT_CONTEXT);
        double halfWidth = size.getWidth() / 2;
        double halfHeight = size.getHeight() / 2;
        double length = line.getP1().distance(line.getP2());
        double dx = length == 0 ? 1 : (line.getX2() - line.getX1()) / length;
        double dy = length == 0 ? 0 : (line.getY2() - line.getY1()) / length;
        double alongLine = halfWidth * Math.abs(dx) + halfHeight * Math.abs(dy);
        double back = inMiddle ? length / 2 : Math.min(length / 2, END_LENGTH + alongLine);
        boolean turn = (dx < 0 || dx == 0 && dy < 0) == above;
        double normalX = turn ? -dy : dy;
        double normalY = turn ? dx : -dx;
        double away = halfWidth * Math.abs(dy) + halfHeight * Math.abs(dx) + LABEL_GAP;
        double centerX = line.getX2() - dx * back + normalX * away;
        double centerY = line.getY2() - dy * back + normalY * away;
        return new Label(text, centerX - halfWidth, centerY - halfHeight - size.getY());
    }

    @Override
    public void paintSelection(Graphics2D g) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.setColor(new Color(SELECTION.getRed(), SELECTION.getGreen(), SELECTION.getBlue(), 90));
        copy.setStroke(new BasicStroke(connection.getStyle().lineWidth() + 6f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        copy.draw(getShape());
        copy.dispose();
    }

    /** Places a shape that points to the right with its tip at the end of a line. */
    protected static Shape atEnd(Line2D line, Shape shape) {
        AffineTransform transform = AffineTransform.getTranslateInstance(line.getX2(), line.getY2());
        transform.rotate(Math.atan2(line.getY2() - line.getY1(), line.getX2() - line.getX1()));
        return transform.createTransformedShape(shape);
    }

    protected static Path2D path(boolean closed, double... coordinates) {
        Path2D path = new Path2D.Double();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int i = 2; i < coordinates.length; i += 2) {
            path.lineTo(coordinates[i], coordinates[i + 1]);
        }
        if (closed) {
            path.closePath();
        }
        return path;
    }

    protected static void paintFilled(Graphics2D g, Shape shape, Color fill) {
        Color line = g.getColor();
        g.setColor(fill);
        g.fill(shape);
        g.setColor(line);
        g.draw(shape);
    }
}
