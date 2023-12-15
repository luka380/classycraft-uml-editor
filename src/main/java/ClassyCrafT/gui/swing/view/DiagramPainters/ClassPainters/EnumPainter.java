package ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters;

import ClassyCrafT.gui.swing.model.DiagramElements.*;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.AttributePainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters.MethodPainter;

import java.awt.*;

public class EnumPainter extends InterClassPainter {
    public EnumPainter(InterClass model) {
        super(model);
    }

    @Override
    public void paint(Graphics2D g) {
        super.paint(g);

        Enum enum1 = (Enum) diagramElement;
        Point point = enum1.getPosition();

        spacer.increment();
        spacer.increment();

        for (String content : enum1.getValues()) {
            g.drawString(content, point.x + 10, point.y + spacer.getSum());
            longestString = Math.max(content.length(), longestString.length()) == longestString.length()? longestString : content;
            spacer.increment();
        }
        printNameBoundary(g);
    }

    @Override
    public void approxSize() {
        Enum enum1 = (Enum) diagramElement;

        spacer.increment();

        for (String content : enum1.getValues()) {
            spacer.increment();
            longestString = Math.max(content.length() + 50, longestString.length()) == longestString.length() ? longestString : content;
        }

        evalSize(null);
        spacer.reset();
    }
}
