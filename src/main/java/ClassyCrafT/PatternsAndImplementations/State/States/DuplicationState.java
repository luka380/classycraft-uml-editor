package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.CommandPattern.AddComponentCommand;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.ClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.EnumPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterfacePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.ProjectView;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;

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
        if (diagramView.selected.isEmpty())
            diagramView.elementAt(e.getPoint()).ifPresent(a -> {
                diagramView.selected.clear();
                diagramView.selected.add(a);
            });

        List<DiagramElement> elementsForDuplication = new ArrayList<>();

        for (ElementPainter elementPainter : diagramView.selected) {
            DiagramElement elem = Mappers.getElement(elementPainter);
            DiagramElement element = null;

            if (elem instanceof Klasa)
                element = new Klasa((Klasa) elem);
            else if (elem instanceof Interfejs)
                element = new Interfejs((Interfejs) elem);
            else if (elem instanceof Enum)
                element = new Enum((Enum) elem);

            if(element != null) {
                element.setName(element.getName() + (int) (Math.random() * 1000000));
                elementsForDuplication.add(element);
            }
        }

        AddComponentCommand addComponentCommand = new AddComponentCommand(diagramView, elementsForDuplication);
        diagramView.commandManager.addCommand(addComponentCommand);//TODO INCORPORATE MOVE INTO ADD TO BE ONE COMMAND

        diagramView.selected.clear();
        diagramView.selected.addAll(
                elementsForDuplication.stream().
                map(Mappers::getPainter).
                collect(Collectors.toList()));

        ProjectView.stateManager.internalChange(StateManager.States.MoveState, diagramView);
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
