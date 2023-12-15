package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.*;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.ClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.EnumPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterfacePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;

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
                return ((ClassPainter) element).diagramElement;
            if (element instanceof EnumPainter)
                return ((EnumPainter) element).diagramElement;
            if (element instanceof InterfacePainter)
                return ((InterfacePainter) element).diagramElement;
        }
        if (element instanceof ConnectionPainter) {
            return ((ConnectionPainter) element).diagramElement;
        }
        return null;
    }
}
