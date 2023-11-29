package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;

import java.awt.*;

public abstract class DiagramElement {

    private Paint paint;
    private Stroke stroke;
    private String name;
    private String description;
    private ElementPainter elementPainter;

    public ElementPainter getElementPainter() {
        return elementPainter;
    }
}
