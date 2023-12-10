package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.InterClassPainter;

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
