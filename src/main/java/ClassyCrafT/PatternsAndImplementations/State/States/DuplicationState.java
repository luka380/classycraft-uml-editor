package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.ClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.EnumPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterfacePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.MainFrame;
import ClassyCrafT.gui.swing.view.ProjectView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DuplicationState implements State {
    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        diagramView.elementAt(e.getPoint()).ifPresent(a->{
            diagramView.selected.clear();
            diagramView.selected.add(a);
        });

        List<DiagramElement> elementsForDuplication = new ArrayList<>();

        for (ElementPainter elementPainter : diagramView.selected) {
            AbstractElementPainter absPainter = (AbstractElementPainter) elementPainter;
            if(absPainter instanceof ClassPainter){
                elementsForDuplication.add(new Klasa((Klasa) absPainter.diagramElement));
            }
            if(absPainter instanceof InterfacePainter){
                elementsForDuplication.add(new Interfejs((Interfejs) absPainter.diagramElement));
            }
            if(absPainter instanceof EnumPainter){
                elementsForDuplication.add(new Enum((Enum) absPainter.diagramElement));
            }
        }

        for (DiagramElement diagramElement : elementsForDuplication) {
            diagramElement.setName(String.valueOf(((int)(Math.random()*1000000))));
            ApplicationFramework.treeModel.getObject().insertNodeInto(diagramElement, diagramView.diagram);
        }

        diagramView.selected = diagramView.painters.stream().filter(o->{
            AbstractElementPainter absp = (AbstractElementPainter) o;
            return elementsForDuplication.contains(absp.diagramElement);
        }).collect(Collectors.toList());

        ProjectView.stateManager.setState(StateManager.States.MoveState);
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
