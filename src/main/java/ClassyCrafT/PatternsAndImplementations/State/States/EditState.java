package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.CommandPattern.EditComponentCommand;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.*;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;
import ClassyCrafT.gui.swing.view.StateViews.ConnectionMenu;
import ClassyCrafT.gui.swing.view.StateViews.EnumMenu;
import ClassyCrafT.gui.swing.view.StateViews.InterfaceMenu;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Optional;

public class EditState implements State {
    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        diagramView.elementAt(e.getPoint()).ifPresent(ep -> {
            DiagramElement element = Mappers.getElement(ep);
            Optional<?> node = Optional.empty();
            if (element instanceof Klasa) {
                node = ClassMenu.show((Klasa) element);
            } else if (element instanceof Interfejs) {
                node = InterfaceMenu.show((Interfejs) element);
            } else if (element instanceof Enum) {
                node = EnumMenu.show((Enum) element);
            } else if (element instanceof Connection) {
                node = ConnectionMenu.show((Connection) element);
                //TODO edit connection
            }

            node.ifPresent(o -> {
                diagramView.painters.stream().
                        filter(p -> p instanceof ConnectionPainter).
                        map(Mappers::getElement).
                        map(r -> (Connection) r).
                        forEach(t -> {
                            if (t.to.equals(element))
                                t.to = (InterClass) o;
                            if (t.from.equals(element))
                                t.from = (InterClass) o;
                        });
                EditComponentCommand editComponentCommand = new EditComponentCommand(diagramView, (InterClass) Mappers.getElement(ep), (InterClass) o);
                diagramView.commandManager.addCommand(editComponentCommand);
            });
        });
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
