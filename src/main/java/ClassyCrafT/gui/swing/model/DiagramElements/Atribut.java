package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Atribut extends ClassContent {
    private String name;
    private String type;
    private AccessModifiers modifier;
    private boolean isStatic = false;

    public Atribut(String name, String type, AccessModifiers modifier, boolean isStatic) {
        this.name = name;
        this.type = type;
        this.modifier = modifier;
        this.isStatic = isStatic;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder().append(type).append(" ").append(name);
        return result.toString();
    }
}
