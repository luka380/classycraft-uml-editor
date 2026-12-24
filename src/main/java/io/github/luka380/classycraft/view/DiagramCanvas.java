package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.controller.Selection;
import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JPanel;

/** The drawing surface. It only paints; {@link DiagramView} decides what part of the diagram it covers. */
class DiagramCanvas extends JPanel {

    private static final Color GRID = new Color(0xE5E7EB);
    private static final int GRID_STEP = 20;
    private static final double GRID_MIN_ZOOM = 0.5;

    private final DiagramScene scene;
    private final Selection selection;
    private Consumer<Graphics2D> overlay;
    private Point2D origin = new Point2D.Double();
    private double zoom = 1;

    DiagramCanvas(DiagramScene scene, Selection selection) {
        this.scene = scene;
        this.selection = selection;
        setName("canvas");
        setBackground(Color.WHITE);
        setFocusable(true);
        // Without a text, Swing would not ask getToolTipText(MouseEvent).
        setToolTipText("");
    }

    void setOverlay(Consumer<Graphics2D> overlay) {
        if (this.overlay != null || overlay != null) {
            this.overlay = overlay;
            repaint();
        }
    }

    /** @param origin the point of the diagram in the top left corner of the canvas */
    void setView(Point2D origin, double zoom) {
        this.origin = origin;
        this.zoom = zoom;
        repaint();
    }

    Point2D toDiagram(Point point) {
        return new Point2D.Double(point.x / zoom + origin.getX(), point.y / zoom + origin.getY());
    }

    Point toCanvas(Point2D point) {
        return new Point((int) Math.round((point.getX() - origin.getX()) * zoom),
                (int) Math.round((point.getY() - origin.getY()) * zoom));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        paintGrid(g);
        g.scale(zoom, zoom);
        g.translate(-origin.getX(), -origin.getY());
        scene.paint(g);
        Set<DiagramElement> selected = selection.getElements();
        selected.forEach(e -> scene.painterOf(e).paintSelection(g));
        if (selected.size() == 1 && selected.iterator().next() instanceof Interclass box) {
            scene.painterOf(box).paintResizeHandle(g);
        }
        if (overlay != null) {
            overlay.accept(g);
        }
        g.dispose();
    }

    private void paintGrid(Graphics2D g) {
        if (zoom < GRID_MIN_ZOOM) {
            return;
        }
        Rectangle clip = g.getClipBounds();
        Rectangle2D area = new Rectangle2D.Double();
        area.setFrameFromDiagonal(toDiagram(clip.getLocation()),
                toDiagram(new Point(clip.x + clip.width, clip.y + clip.height)));
        g.setColor(GRID);
        for (double x = Math.floor(area.getX() / GRID_STEP) * GRID_STEP; x <= area.getMaxX(); x += GRID_STEP) {
            for (double y = Math.floor(area.getY() / GRID_STEP) * GRID_STEP; y <= area.getMaxY(); y += GRID_STEP) {
                Point dot = toCanvas(new Point2D.Double(x, y));
                g.fillRect(dot.x, dot.y, 2, 2);
            }
        }
    }

    /**
     * Selects the element under the mouse before the context menu opens, so that the menu always
     * belongs to it. Swing does not pass this click on to the mouse listeners.
     */
    @Override
    public Point getPopupLocation(MouseEvent event) {
        if (event != null) {
            scene.elementAt(toDiagram(event.getPoint())).filter(e -> !selection.contains(e))
                    .ifPresent(e -> selection.set(List.of(e)));
        }
        return super.getPopupLocation(event);
    }

    /** Shows the description of the element under the mouse. */
    @Override
    public String getToolTipText(MouseEvent event) {
        return scene.elementAt(toDiagram(event.getPoint())).map(DiagramElement::getDescription)
                .filter(text -> !text.isEmpty()).map(PlainText::of).orElse(null);
    }
}
