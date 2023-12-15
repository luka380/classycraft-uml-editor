package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.ProjectView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Rectangle2D;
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
            diagramView.elementAt(e.getPoint()).
                    ifPresent(o -> diagramView.selected.add(o));
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        Set<DiagramElement> connectionsForRemoval = new HashSet<>();
        for (ElementPainter p : diagramView.selected) {
            connectionsForRemoval.addAll(diagramView.painters.stream().
                    filter((painter) -> painter instanceof ConnectionPainter).
                    map(o->(Connection)((AbstractElementPainter)o).diagramElement).
                    filter(pain -> pain.to.equals(((AbstractElementPainter)p).diagramElement) || pain.from.equals(((AbstractElementPainter)p).diagramElement)).
                    collect(Collectors.toSet()));

            if (!(p instanceof ConnectionPainter))
                ApplicationFramework.treeModel.getObject().removeNodeFromParent(((AbstractElementPainter)p).diagramElement);
            else
                connectionsForRemoval.add(((ConnectionPainter)p).diagramElement);
        }
        for (DiagramElement elp : connectionsForRemoval) {
            ApplicationFramework.treeModel.getObject().removeNodeFromParent(elp);
        }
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
