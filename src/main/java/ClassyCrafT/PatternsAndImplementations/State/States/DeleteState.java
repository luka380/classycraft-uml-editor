package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.CommandPattern.DeleteComponentCommand;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterfacePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DeleteState implements State {

    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        if (diagramView.selected.isEmpty())
            diagramView.elementAt(e.getPoint()).ifPresent(o -> diagramView.selected.add(o));
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        Set<DiagramElement> elementsForRemoval = diagramView.selected.stream().
                map(Mappers::getElement).
                collect(Collectors.toSet());
        List<InterClass> elementsForChecking = elementsForRemoval.stream().
                filter(u->u instanceof InterClass).
                map(o->(InterClass)o).
                collect(Collectors.toList());
        elementsForRemoval.addAll(diagramView.painters.stream().
                filter(p->p instanceof ConnectionPainter).
                map(o->(Connection)Mappers.getElement(o)).
                filter(c->elementsForChecking.contains(c.to) || elementsForChecking.contains(c.from)).
                collect(Collectors.toList()));

        DeleteComponentCommand deleteComponentCommand = new DeleteComponentCommand(diagramView, new ArrayList<>(elementsForRemoval));
        diagramView.commandManager.addCommand(deleteComponentCommand);
        diagramView.selected.clear();
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
//        ProjectView.stateManager.internalChange(StateManager.States.SelectionState, diagramView);//TODO MAYBE ENABLE THIS TO BE ABLE TO AUTOMATICALLY SELECT MORE ELEMENTS IN DELETE STATE
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
