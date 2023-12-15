package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.*;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;
import ClassyCrafT.gui.swing.view.StateViews.EnumMenu;
import ClassyCrafT.gui.swing.view.StateViews.InterfaceMenu;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Optional;

public class EditState implements State {
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        for (ElementPainter ep : diagramView.painters) {
            if (ep.elementAt(e.getPoint()) != null) {
                if (ep.elementAt(e.getPoint()) != null && ep instanceof InterClassPainter) {
                    DiagramElement element = Mappers.getDiagramElementsFromPainter(ep);
                    Optional<?> node;
                    if (element instanceof Klasa) {
                        node = ClassMenu.show((Klasa) ((InterClassPainter) ep).diagramElement);
                    } else if (element instanceof Interfejs) {
                        node = InterfaceMenu.show((Interfejs) ((InterClassPainter) ep).diagramElement);
                    } else if (element instanceof Enum) {
                        node = EnumMenu.show((Enum) ((InterClassPainter) ep).diagramElement);
                    } else
                        continue;

                    node.ifPresent(o -> {
                        diagramView.painters.stream().
                                filter(p -> p instanceof ConnectionPainter).
                                map(Mappers::getDiagramElementsFromPainter).
                                map(r -> (Connection) r).
                                forEach(t -> {
                                    if (t.to.equals(element))
                                        t.to = (InterClass) node.get();
                                    if (t.from.equals(element))
                                        t.from = (InterClass) node.get();
                                });
                        ApplicationFramework.treeModel.getObject().replaceNode(element, (CTreeNode) o);
                    });
                }
            }
        }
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
