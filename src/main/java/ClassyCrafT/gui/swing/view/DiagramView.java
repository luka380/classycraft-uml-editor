package ClassyCrafT.gui.swing.view;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.stream.Collectors;

public class DiagramView extends JInternalFrame implements Subscriber<CTreeNodeEvent> {

    public List<ElementPainter> painters;
    public JPanel panel;
    public CDiagram diagram;
    public Point scale = ApplicationFramework.workingAreaView.projectView.zoomScale;

    public DiagramView(CDiagram diagram) {
        setDoubleBuffered(true);

        this.diagram = diagram;
        diagram.addSubscriber(this);
        panel = new Framework();

        reval();

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        this.add(scrollPane);
        panel.addMouseWheelListener(new MouseAdapter() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                scale.setLocation(new Point(scale.x - e.getUnitsToScroll(), scale.y - e.getUnitsToScroll()));
                repaint();
            }
        });
    }

    @Override
    public void update(CTreeNodeEvent message) {
        reval();
        panel.repaint();
    }

    public void reval() {
        Dimension dimension = this.getPreferredSize();

        painters = diagram.children.
                stream().
                map(Mappers::getPainter).
                collect(Collectors.toList());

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

            JViewport vp = ((JScrollPane) panel.getParent().getParent()).getViewport();
            Point pe = vp.getViewPosition();
            pe.x = (int) (pe.x + vp.getSize().getWidth() / 2);
            pe.y = (int) (pe.y + vp.getSize().getHeight() / 2);

            g.translate(pe.x, pe.y);
            ((Graphics2D) g).scale((double) scale.x / 100, (double) scale.y / 100);
            g.translate(-pe.x, -pe.y);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(5));

            for (ElementPainter e : painters) {
                e.paint(g2d);
            }
            Rectangle2D rec = new Rectangle2D.Double(0, 0, this.getWidth(), this.getHeight());
            g2d.draw(rec);
        }
    }
}
