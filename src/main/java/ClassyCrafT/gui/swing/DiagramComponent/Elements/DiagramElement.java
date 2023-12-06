package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.Project_Explorer.CTreeNode;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Setter
@Getter
public abstract class DiagramElement extends CTreeNode {

    private Color paint;
    private int stroke;
    private String name;
    private String description;

    public DiagramElement(String name) {
        super(name);

        stroke = 5;
        paint = Color.BLACK;
    }

    public static class ElementBuilder {
        protected Color paint;
        protected int stroke = 5;
        protected String name;
        protected String description;
        protected CTreeNode parent;

        public ElementBuilder setPaint(Color paint) {
            this.paint = paint;
            return this;
        }

        public ElementBuilder setStroke(int stroke) {
            this.stroke = stroke;
            return this;
        }

        public ElementBuilder setName(String name) {
            this.name = name;
            return this;
        }

        public ElementBuilder setDescription(String description) {
            this.description = description;
            return this;
        }

        public ElementBuilder setParent(CTreeNode parent) {
            this.parent = parent;
            return this;
        }

        public DiagramElement build() {
            if (paint == null || name == null || description == null)
                throw new IllegalArgumentException("something is null and cant be");

            DiagramElement diagramElement = new DiagramElement(name) {
            };
            diagramElement.description = description;
            diagramElement.paint = paint;
            diagramElement.stroke = stroke;
            diagramElement.parent = parent;
            return diagramElement;
        }
    }
}
