package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.controller.Selection;
import io.github.luka380.classycraft.observer.Subscriber;
import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.NodeEvent;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.state.MouseInput;
import io.github.luka380.classycraft.state.Tool;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.util.Collection;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler;

/** One tab: an open diagram with its selection, zoom and scroll position. It observes the diagram. */
public class DiagramView extends JPanel implements DiagramEditor {

    /** Small enough to show the largest diagram as a whole. */
    private static final double MIN_ZOOM = 0.01;
    private static final double MAX_ZOOM = 4;
    private static final double MAX_FIT_ZOOM = 1.5;
    private static final double MARGIN = 40;

    /** Receives what happens on the canvas. The package view implements it and is the mediator. */
    interface Listener {

        void mousePressed(DiagramView view, MouseInput input);

        void mouseDragged(DiagramView view, MouseInput input);

        void mouseReleased(DiagramView view, MouseInput input);

        /** @return whether the wheel was used for something other than scrolling */
        boolean mouseWheelMoved(DiagramView view, MouseInput input, double rotation, boolean zoomKey);

        void toolDropped(DiagramView view, Tool tool, Point2D point);

        void viewChanged(DiagramView view);
    }

    private final Diagram diagram;
    private final DiagramScene scene;
    private final Selection selection = new Selection();
    private final Listener listener;
    private final Subscriber<NodeEvent> modelObserver = this::update;
    private final DiagramCanvas canvas;
    private final JScrollPane scrollPane;
    private final JLabel description = new JLabel();

    private double zoom = 1;
    /** An area that must stay reachable although nothing is drawn there, so that zooming can centre. */
    private Rectangle2D extra = new Rectangle2D.Double();
    private Rectangle2D area = new Rectangle2D.Double();
    private boolean areaIsOld;

    DiagramView(Diagram diagram, Listener listener, JPopupMenu menu) {
        super(new BorderLayout());
        this.diagram = diagram;
        this.listener = listener;
        scene = new DiagramScene(diagram);
        canvas = new DiagramCanvas(scene, selection);
        canvas.setComponentPopupMenu(menu);
        canvas.setTransferHandler(new DropHandler());
        scrollPane = new JScrollPane(canvas);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(20);
        description.setName("diagram-description");
        description.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        description.setForeground(new Color(0x4B5563));
        add(description, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        MouseAdapter mouse = new CanvasMouse();
        canvas.addMouseListener(mouse);
        canvas.addMouseMotionListener(mouse);
        canvas.addMouseWheelListener(mouse);
        selection.addSubscriber(s -> {
            canvas.repaint();
            listener.viewChanged(this);
        });
        diagram.addSubscriber(modelObserver);
        showDescription();
        updateArea();
    }

    /** Must be called when the tab is closed; the diagram would otherwise keep the view alive. */
    void close() {
        diagram.removeSubscriber(modelObserver);
    }

    private void update(NodeEvent event) {
        switch (event.type()) {
            case CHILD_ADDED -> scene.invalidate(event.child());
            case CHILD_REMOVED -> {
                scene.invalidate(event.child());
                selection.remove(event.child());
            }
            case CHANGED -> {
                scene.invalidate(event.source());
                showDescription();
            }
        }
        canvas.repaint();
        // Many elements can move at once, and the size of the canvas only matters after the last one.
        if (!areaIsOld) {
            areaIsOld = true;
            SwingUtilities.invokeLater(this::updateArea);
        }
    }

    private void showDescription() {
        String text = diagram.getDescription().replace('\n', ' ');
        description.setText(PlainText.of(text));
        description.setVisible(!text.isEmpty());
    }

    @Override
    public Diagram getDiagram() {
        return diagram;
    }

    @Override
    public DiagramScene getScene() {
        return scene;
    }

    @Override
    public Selection getSelection() {
        return selection;
    }

    @Override
    public void setOverlay(Consumer<Graphics2D> overlay) {
        canvas.setOverlay(overlay);
    }

    // ---- zoom and position ----

    @Override
    public double getZoom() {
        return zoom;
    }

    /** The visible part in the coordinates of the diagram. */
    private Rectangle2D visibleArea() {
        JViewport viewport = scrollPane.getViewport();
        Point2D corner = canvas.toDiagram(viewport.getViewPosition());
        return new Rectangle2D.Double(corner.getX(), corner.getY(),
                viewport.getExtentSize().width / zoom, viewport.getExtentSize().height / zoom);
    }

    @Override
    public void setZoom(double newZoom, Point2D anchor) {
        double limited = Math.clamp(newZoom, MIN_ZOOM, MAX_ZOOM);
        Rectangle2D visible = visibleArea();
        Point2D fixed = anchor != null ? anchor : new Point2D.Double(visible.getCenterX(), visible.getCenterY());
        double x = fixed.getX() - (fixed.getX() - visible.getX()) * zoom / limited;
        double y = fixed.getY() - (fixed.getY() - visible.getY()) * zoom / limited;
        zoom = limited;
        showFrom(x, y);
        listener.viewChanged(this);
    }

    @Override
    public void zoomToFit() {
        Rectangle2D content = scene.getBounds();
        Dimension extent = scrollPane.getViewport().getExtentSize();
        zoom = Math.clamp(Math.min(extent.width / (content.getWidth() + MARGIN),
                extent.height / (content.getHeight() + MARGIN)), MIN_ZOOM, MAX_FIT_ZOOM);
        showFrom(content.getCenterX() - extent.width / zoom / 2, content.getCenterY() - extent.height / zoom / 2);
        listener.viewChanged(this);
    }

    @Override
    public void reveal(Collection<DiagramElement> elements) {
        Rectangle2D visible = visibleArea();
        elements.stream().map(e -> scene.painterOf(e).getPaintedBounds()).reduce(Rectangle2D::createUnion)
                .filter(area -> !visible.contains(area))
                .ifPresent(area -> showFrom(start(area.getX(), area.getWidth(), visible.getWidth()),
                        start(area.getY(), area.getHeight(), visible.getHeight())));
    }

    /** Puts something into the middle or, if it is too long for that, shows where it begins. */
    private static double start(double place, double length, double visible) {
        return place - Math.max(MARGIN / 2, (visible - length) / 2);
    }

    /** The view can be moved until only the edge of the diagram is left. */
    @Override
    public void pan(int dx, int dy) {
        Rectangle2D visible = visibleArea();
        Rectangle2D content = scene.getBounds();
        content.add(0, 0);
        double x = Math.clamp(visible.getX() + dx / zoom,
                content.getX() - visible.getWidth() + MARGIN, Math.max(content.getMaxX() - MARGIN, 0));
        double y = Math.clamp(visible.getY() + dy / zoom,
                content.getY() - visible.getHeight() + MARGIN, Math.max(content.getMaxY() - MARGIN, 0));
        showFrom(x, y);
    }

    private void showFrom(double x, double y) {
        Dimension extent = scrollPane.getViewport().getExtentSize();
        extra = new Rectangle2D.Double(x, y, extent.width / zoom, extent.height / zoom);
        updateArea();
        scrollPane.getViewport().setViewPosition(canvas.toCanvas(new Point2D.Double(x, y)));
    }

    /**
     * Makes the canvas cover all elements and the extra area. If it grows to the left or to the top,
     * the scroll position is corrected, so that nothing jumps on the screen.
     */
    private void updateArea() {
        areaIsOld = false;
        Rectangle2D wanted = wantedArea();
        Dimension size = new Dimension((int) Math.round(wanted.getWidth() * zoom),
                (int) Math.round(wanted.getHeight() * zoom));
        if (wanted.equals(area) && size.equals(canvas.getPreferredSize())) {
            return;
        }
        Point2D corner = canvas.toDiagram(scrollPane.getViewport().getViewPosition());
        area = wanted;
        canvas.setView(new Point2D.Double(wanted.getX(), wanted.getY()), zoom);
        canvas.setPreferredSize(size);
        JViewport viewport = scrollPane.getViewport();
        viewport.setViewSize(new Dimension(Math.max(size.width, viewport.getExtentSize().width),
                Math.max(size.height, viewport.getExtentSize().height)));
        viewport.setViewPosition(atLeastZero(canvas.toCanvas(corner)));
        canvas.revalidate();
    }

    private Rectangle2D wantedArea() {
        Rectangle2D content = scene.getBounds();
        double space = MARGIN / 2;
        Rectangle2D wanted = new Rectangle2D.Double(extra.getX(), extra.getY(), extra.getWidth(), extra.getHeight());
        wanted.add(Math.max(content.getMaxX() + space, wanted.getX()),
                Math.max(content.getMaxY() + space, wanted.getY()));
        // Lines may stick out a little at the edge of the surface; that is no reason to scroll.
        double tolerance = extra.isEmpty() ? MARGIN : 1;
        if (content.getX() - space < wanted.getX() - tolerance) {
            wanted.add(content.getX() - space, wanted.getY());
        }
        if (content.getY() - space < wanted.getY() - tolerance) {
            wanted.add(wanted.getX(), content.getY() - space);
        }
        return wanted;
    }

    private static Point atLeastZero(Point point) {
        return new Point(Math.max(0, point.x), Math.max(0, point.y));
    }

    // ---- mouse ----

    /** Translates Swing events. Only the main button works with the tools; the other opens the menu. */
    private final class CanvasMouse extends MouseAdapter {

        private boolean pressed;

        private MouseInput toInput(MouseEvent event) {
            Point visible = SwingUtilities.convertPoint(canvas, event.getPoint(), scrollPane.getViewport());
            boolean extend = event.isShiftDown() || event.isControlDown() || event.isMetaDown();
            return new MouseInput(canvas.toDiagram(event.getPoint()), visible, event.getClickCount(), extend);
        }

        @Override
        public void mousePressed(MouseEvent event) {
            canvas.requestFocusInWindow();
            if (SwingUtilities.isLeftMouseButton(event) && !event.isPopupTrigger()) {
                pressed = true;
                listener.mousePressed(DiagramView.this, toInput(event));
            }
        }

        @Override
        public void mouseDragged(MouseEvent event) {
            if (pressed) {
                canvas.scrollRectToVisible(new Rectangle(event.getPoint()));
                listener.mouseDragged(DiagramView.this, toInput(event));
            }
        }

        @Override
        public void mouseReleased(MouseEvent event) {
            if (pressed && SwingUtilities.isLeftMouseButton(event)) {
                pressed = false;
                listener.mouseReleased(DiagramView.this, toInput(event));
            }
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent event) {
            boolean zoomKey = event.isControlDown() || event.isMetaDown();
            if (!listener.mouseWheelMoved(DiagramView.this, toInput(event), event.getPreciseWheelRotation(), zoomKey)) {
                scrollPane.dispatchEvent(SwingUtilities.convertMouseEvent(canvas, event, scrollPane));
            }
        }
    }

    /** Accepts boxes that are dragged from the toolbar. */
    private final class DropHandler extends TransferHandler {

        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDrop() && support.isDataFlavorSupported(ToolTransfer.FLAVOR);
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }
            try {
                Tool tool = (Tool) support.getTransferable().getTransferData(ToolTransfer.FLAVOR);
                Point2D point = canvas.toDiagram(support.getDropLocation().getDropPoint());
                // The dialog must wait until the drop is over, or the mouse would stay captured.
                SwingUtilities.invokeLater(() -> listener.toolDropped(DiagramView.this, tool, point));
                return true;
            } catch (UnsupportedFlavorException | IOException e) {
                return false;
            }
        }
    }

    /** Where a point of the diagram is on the canvas. Used by GUI tests. */
    Point locate(DiagramElement element) {
        Rectangle2D bounds = scene.painterOf(element).getShape().getBounds2D();
        return canvas.toCanvas(new Point2D.Double(bounds.getCenterX(), bounds.getCenterY()));
    }

    DiagramCanvas getCanvas() {
        return canvas;
    }
}
