package ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.InterClass;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.InterClassPainter;

import java.awt.*;

public class InterfacePainter extends InterClassPainter {
    public InterfacePainter(InterClass model) {
        super(model);
    }

    @Override
    public DiagramElement elementAt(Point point) {
        if (shape.contains(point))
            return model;
        return null;
    }
}
