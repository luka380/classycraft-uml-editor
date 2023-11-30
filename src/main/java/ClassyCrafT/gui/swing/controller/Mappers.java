package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enum;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.*;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.ClassPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.EnumPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.InterfacePainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;

public class Mappers {
    public static ElementPainter getPainter(CTreeNode element) {
        if (element instanceof InterClass) {
            if (element instanceof Klasa)
                return new ClassPainter((Klasa) element);
            if (element instanceof Enum)
                return new EnumPainter((Enum) element);
            if (element instanceof Interfejs)
                return new InterfacePainter((Interfejs) element);
        }
        if (element instanceof Connection) {
            return new ConnectionPainter((Connection) element);
        }
        return null;
    }
}
