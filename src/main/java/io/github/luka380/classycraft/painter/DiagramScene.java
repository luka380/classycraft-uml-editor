package io.github.luka380.classycraft.painter;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** All painters of one diagram. The canvas, the picture export, the printer and previews share it. */
public class DiagramScene {

    private static final double HEADER_GAP = 14;

    private final Diagram diagram;
    private final Map<DiagramElement, ElementPainter> painters = new IdentityHashMap<>();
    private Map<Connection, Double> parallels;

    public DiagramScene(Diagram diagram) {
        this.diagram = diagram;
    }

    public Diagram getDiagram() {
        return diagram;
    }

    public ElementPainter painterOf(DiagramElement element) {
        ElementPainter painter = painters.get(element);
        if (painter == null) {
            painter = PainterFactory.create(element, this);
            painters.put(element, painter);
        }
        return painter;
    }

    public InterclassPainter painterOf(Interclass interclass) {
        return (InterclassPainter) painterOf((DiagramElement) interclass);
    }

    /** Must be called when an element was changed, added or removed. */
    public void invalidate(ClassyNode element) {
        if (element instanceof DiagramElement diagramElement) {
            painters.remove(diagramElement);
        }
        parallels = null;
    }

    /**
     * Connections between the same two boxes are drawn next to each other: two of them get the
     * places -0.5 and 0.5, a single one 0.
     */
    double parallelPosition(Connection connection) {
        if (parallels == null) {
            Map<Set<Interclass>, List<Connection>> groups = new HashMap<>();
            for (Connection c : diagram.getConnections()) {
                Set<Interclass> ends = c.getFrom() == c.getTo() ? Set.of(c.getFrom()) : Set.of(c.getFrom(), c.getTo());
                groups.computeIfAbsent(ends, k -> new ArrayList<>()).add(c);
            }
            parallels = new IdentityHashMap<>();
            for (List<Connection> group : groups.values()) {
                Interclass first = group.getFirst().getFrom();
                for (int i = 0; i < group.size(); i++) {
                    double place = i - (group.size() - 1) / 2.0;
                    // Seen from the other end, left and right change places.
                    parallels.put(group.get(i), group.get(i).getFrom() == first ? place : -place);
                }
            }
        }
        return parallels.getOrDefault(connection, 0.0);
    }

    /** The topmost element at a point. Boxes lie on top of connections. */
    public Optional<DiagramElement> elementAt(Point2D point) {
        List<DiagramElement> order = paintingOrder();
        return order.reversed().stream().filter(e -> painterOf(e).contains(point)).findFirst();
    }

    public Optional<Interclass> interclassAt(Point2D point) {
        return diagram.getInterclasses().reversed().stream().filter(e -> painterOf(e).contains(point)).findFirst();
    }

    /** Every element that the area touches. */
    public List<DiagramElement> elementsIn(Rectangle2D area) {
        return diagram.getElements().stream().filter(e -> painterOf(e).intersects(area)).toList();
    }

    private List<DiagramElement> paintingOrder() {
        List<DiagramElement> order = new ArrayList<>(diagram.getConnections());
        order.addAll(diagram.getInterclasses());
        return order;
    }

    /** The area of all elements, or an empty rectangle for an empty diagram. */
    public Rectangle2D getBounds() {
        return diagram.getElements().stream().map(e -> painterOf(e).getPaintedBounds())
                .reduce(Rectangle2D::createUnion).orElseGet(Rectangle2D.Double::new);
    }

    public void paint(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        paintingOrder().forEach(e -> painterOf(e).paint(g));
    }

    /** The area of the diagram with its title and description above it, as in a picture or on paper. */
    public Rectangle2D getPageBounds() {
        Rectangle2D bounds = getBounds();
        double width = bounds.getWidth();
        double height = 0;
        for (Heading line : heading()) {
            Rectangle2D text = line.font().getStringBounds(line.text(), ElementPainter.FONT_CONTEXT);
            width = Math.max(width, text.getWidth());
            height += text.getHeight();
        }
        return new Rectangle2D.Double(bounds.getX(), bounds.getY() - height - HEADER_GAP, width,
                bounds.getHeight() + height + HEADER_GAP);
    }

    public void paintPage(Graphics2D g) {
        Rectangle2D page = getPageBounds();
        paint(g);
        g.setColor(new Color(0x1F2937));
        double y = page.getY();
        for (Heading line : heading()) {
            Rectangle2D text = line.font().getStringBounds(line.text(), ElementPainter.FONT_CONTEXT);
            g.setFont(line.font());
            g.drawString(line.text(), (float) page.getX(), (float) (y - text.getY()));
            y += text.getHeight();
        }
    }

    private record Heading(String text, Font font) {
    }

    private List<Heading> heading() {
        List<Heading> lines = new ArrayList<>();
        lines.add(new Heading(diagram.getName(), new Font(Font.SANS_SERIF, Font.BOLD, 18)));
        diagram.getDescription().lines().filter(l -> !l.isBlank())
                .forEach(l -> lines.add(new Heading(l, new Font(Font.SANS_SERIF, Font.PLAIN, 13))));
        return lines;
    }
}
