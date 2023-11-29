package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableModel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DiagramView extends JPanel implements Subscriber<TransferObject<DiagramElement>>{

    List<ElementPainter> painters;
    List<DiagramElement> elements;
    List<DiagramElement> selectedElements;

    public DiagramView() {
        painters = new ArrayList<>();
        elements = new ArrayList<>();
    }

    @Override
    public void update(TransferObject<DiagramElement> message) {
        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (DiagramElement e : elements) {
            e.getElementPainter().paint((Graphics2D) g, e);
        }
    }
}
