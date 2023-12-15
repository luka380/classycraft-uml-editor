package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.ComponentFactory;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.StateViews.InterClassChooser;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class AddClassState implements State {
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        InterClassChooser chooser = new InterClassChooser();
        if (JOptionPane.showConfirmDialog(null, chooser, "Select type:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return;

        ComponentFactory factory = new ComponentFactory();
        InterClass interClass = (InterClass) factory.createInterClass(chooser.type);
        if (interClass == null)
            return;
        interClass.setPosition(e.getPoint());
        ElementPainter pe = Mappers.getPainter(interClass);
        pe.approxSize();

        if (diagramView.elementAt(((AbstractElementPainter) pe).shape).isPresent()) {
            int option = JOptionPane.showConfirmDialog(null, "This component is interfering with another component do you want to move it?");
            if (option != 0)
                return;
            //TODO ADD MOVE STATE
        }
        ApplicationFramework.treeModel.getObject().insertNodeInto(interClass, diagramView.diagram);
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
