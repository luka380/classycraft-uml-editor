package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.Patterns.AbstractFactory.IInterClass;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
public abstract class InterClass extends DiagramElement implements IInterClass {

    private Dimension size;
    private Point position;
    private boolean visibility;

    public InterClass(String name) {
        super(name);
    }

    protected static class ElementBuilder extends DiagramElement.ElementBuilder {
        private Dimension size;
        private Point position;
        private boolean visibility;

        public ElementBuilder setSize(Dimension size) {
            this.size = size;
            return this;
        }

        public ElementBuilder setPosition(Point position) {
            this.position = position;
            return this;
        }

        public ElementBuilder setVisibility(boolean visibility) {
            this.visibility = visibility;
            return this;
        }

        public InterClass build() {
            InterClass el = (InterClass) super.build();
            el.size = size;
            el.position = position;
            el.visibility = visibility;
            return el;
        }
    }
}
