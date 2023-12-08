package ClassyCrafT.Patterns.State.States;

import ClassyCrafT.Patterns.State.State;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.AccessModifiers;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enums.Atribut;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Klasa;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Metod;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.List;

public class AddClassState implements State {
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        Klasa k = new Klasa("klasa1");
        k.setSize(new Dimension(200, 200));
        k.setPosition(e.getPoint());
        k.addContent(new Atribut("atr1", "String", AccessModifiers.PUBLIC, false));
        k.addContent(new Atribut("atr2", "Integer", AccessModifiers.PRIVATE, false));
        Atribut atr = new Atribut("atr3", "List<>", AccessModifiers.PUBLIC, false);
        k.addContent(new Metod(List.of(atr), AccessModifiers.PUBLIC, "String", "vratiString", -1));
        CTreeItem parent = ApplicationFramework.treeModel.getObject().findItemEquivalent(diagramView.diagram);
        ApplicationFramework.treeModel.getObject().insertNodeInto(new CTreeItem(k), parent);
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
