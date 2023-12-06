package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enum;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.*;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.ClassPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.EnumPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.InterfacePainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.InterClassPainter;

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

    public static DiagramElement getDiagramElementsFromPainter(ElementPainter element) {
        if (element instanceof InterClassPainter) {
            if (element instanceof ClassPainter)
                return ((ClassPainter) element).model;
            if (element instanceof EnumPainter)
                return ((EnumPainter) element).model;
            if (element instanceof InterfacePainter)
                return ((InterfacePainter) element).model;
        }
        if (element instanceof ConnectionPainter) {
            return ((ConnectionPainter) element).connection;
        }
        return null;
    }
}
