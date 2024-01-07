package ClassyCrafT.gui.swing.view;

import ClassyCrafT.PatternsAndImplementations.CommandPattern.CommandManager;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DiagramView extends JInternalFrame implements Subscriber<CTreeNodeEvent> {

    public final List<ElementPainter> selected;
    public final CObModel<ElementPainter> temporaryPainter;
    public List<ElementPainter> painters;
    public JPanel panel;
    public CDiagram diagram;
    public Point scale = new Point(100, 100);
    public CommandManager commandManager = new CommandManager();
    public boolean changed = true;
    private AffineTransform af = new AffineTransform();

    public DiagramView(CDiagram diagram) {
        setDoubleBuffered(true);

        this.diagram = diagram;
        diagram.addSubscriber(this);
        panel = new Framework();

        selected = new ArrayList<>();
        temporaryPainter = new CObModel<>(null);
        temporaryPainter.addSubscriber(message -> {
            if (message != null)
                reval();
        });

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        evalScale();
        referesh();

        this.add(scrollPane);
    }

    @Override
    public void update(CTreeNodeEvent message) {
        changed = true;
        referesh();
    }

    private void referesh() {
        painters = diagram.children.
                stream().
                peek(p -> {
                    p.removeAllSubscribers();
                    p.addSubscriber(this::repaintAll);
                }).
                map(Mappers::getPainter).
                collect(Collectors.toList());
        reval();
    }

    public void repaintAll(CTreeNodeEvent e) {
        reval();
    }

    public void reval() {
        Dimension dimension = panel.getPreferredSize();

        diagram.children.forEach((d) -> {
            if (d instanceof InterClass) {
                Point pos = ((InterClass) d).getPosition();
                Dimension dis = ((InterClass) d).getSize();
                dimension.width = Math.max(dimension.width, pos.x + dis.width + 10);
                dimension.height = Math.max(dimension.height, pos.y + dis.height + 10);
            }
        });

        panel.setPreferredSize(dimension);
        panel.revalidate();
        panel.repaint();
    }

    public void evalScale() {
        JViewport vp = (JViewport) panel.getParent();
        Point pe = vp.getViewPosition();
        pe.x = (int) (pe.x + vp.getSize().getWidth() / 2);
        pe.y = (int) (pe.y + vp.getSize().getHeight() / 2);

        af = new AffineTransform();
        af.translate(pe.x, pe.y);
        af.scale((double) scale.x / 100, (double) scale.y / 100);
        af.translate(-pe.x, -pe.y);
    }

    public Point transform(Point point) {
        try {
            Point2D p = af.inverseTransform(point, null);
            return new Point((int) p.getX(), (int) p.getY());
        } catch (Exception t) {
            return point;
        }
    }

    public Optional<ElementPainter> elementAt(Shape s) {
        for (ElementPainter p : painters) {
            if (p.elementAt(s) != null)
                return Optional.of(p);
        }
        return Optional.empty();
    }

    public List<ElementPainter> elementListAt(Shape s) {
        List<ElementPainter> ps = new ArrayList<>();
        for (ElementPainter p : painters) {
            if (p.elementAt(s) != null)
                ps.add(p);
        }
        return ps;
    }

    public Optional<ElementPainter> elementAt(ElementPainter elementPainter) {
        for (ElementPainter p : painters) {
            if (!(p instanceof ConnectionPainter) && ((AbstractElementPainter) p).diagramElement != ((AbstractElementPainter) elementPainter).diagramElement) {
                elementPainter.approxSize();
                if (p.elementAt(((AbstractElementPainter) elementPainter).shape) != null)
                    return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    public Optional<ElementPainter> elementAt(Point point) {
        for (ElementPainter p : painters) {
            if (p.elementAt(point) != null)
                return Optional.of(p);
        }
        return Optional.empty();
    }

    private class Framework extends JPanel {
        public Framework() {
            super();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            RenderingHints rh = new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            rh.add(new RenderingHints(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY));
            rh.add(new RenderingHints(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON));
            g2d.setRenderingHints(rh);

            evalScale();
            g2d.transform(af);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));

            painters.sort((a, b) -> {
                if (a instanceof InterClassPainter && b instanceof InterClassPainter || a instanceof ConnectionPainter && b instanceof ConnectionPainter)
                    return 0;
                else if (a instanceof InterClassPainter)
                    return -1;
                else if (a instanceof ConnectionPainter)
                    return 1;
                return 0;
            });

            for (ElementPainter e : painters) {
                e.paint(g2d);
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(2));
            }

            if (temporaryPainter.getObject() != null) {
                temporaryPainter.getObject().paint(g2d);
                temporaryPainter.setObject(null);
            }
        }
    }
}
