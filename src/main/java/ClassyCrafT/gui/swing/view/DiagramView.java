package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.InterClass;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.controller.Mappers;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseWheelEvent;
import java.util.List;
import java.util.stream.Collectors;

public class DiagramView extends JInternalFrame implements Subscriber<DiagramElement> {

    public List<ElementPainter> painters;
    public JPanel panel;
    public CDiagram diagram;
    public Point scale = ApplicationFramework.workingAreaView.projectView.zoomScale;

    public DiagramView(CDiagram diagram) {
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
    public void update(DiagramElement message) {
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
            Dimension dimension = this.getPreferredSize();

            Graphics2D g2d = (Graphics2D) g;
            g2d.translate(dimension.width / 2, dimension.height / 2);
            g2d.scale((double) scale.x / 100, (double) scale.y / 100);
            g2d.translate(-dimension.width / 2, -dimension.height / 2);

            RenderingHints rh = new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            rh.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHints(rh);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(5));

            for (ElementPainter e : painters) {
                e.paint(g2d);
            }
        }
    }
}
