package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.controller.FrameworkMouseListener;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DiagramView extends JInternalFrame implements Subscriber<TransferObject<CDiagram>> {

    public List<ElementPainter> painters;
    public List<DiagramElement> selectedElements;
    public JPanel panel;

    public DiagramView(CDiagram tabPanel) {
        painters = new ArrayList<>();
        panel = new Framework();
        this.add(panel);

        initComponents();
    }

    private void initComponents() {
        FrameworkMouseListener mouseListener = new FrameworkMouseListener(this);
        this.addMouseListener(mouseListener);
        this.addMouseMotionListener(mouseListener);
    }

    @Override
    public void update(TransferObject<CDiagram> message) {
        panel.repaint();
    }

    private class Framework extends JPanel {
        public Framework() {
            super();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            RenderingHints rh = new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            rh.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            ((Graphics2D) g).setRenderingHints(rh);

            g.setColor(Color.BLACK);
            ((Graphics2D) g).setStroke(new BasicStroke(5));

            for (ElementPainter e : painters) {
                e.paint((Graphics2D) g);
            }
        }
    }
}
