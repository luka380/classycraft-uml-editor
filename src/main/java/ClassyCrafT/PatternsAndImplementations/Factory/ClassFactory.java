package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ClassFactory extends AbstractCNodeFactory{
    @Override
    protected CNodeI createCNode() {
        Klasa k = new Klasa("klasa1");
        k.setSize(new Dimension(200, 200));
        k.addContent(new Atribut("atr1", "String", AccessModifiers.PUBLIC, false));
        k.addContent(new Atribut("atr2", "Integer", AccessModifiers.PRIVATE, false));
        Atribut atr = new Atribut("atr3", "List<>", AccessModifiers.PUBLIC, false);
        k.addContent(new Metod(List.of(atr), AccessModifiers.PUBLIC, "String", "vratiString", -1));
        Klasa try1 = ClassMenu.show(k).classObj;
        return try1;
    }
}
