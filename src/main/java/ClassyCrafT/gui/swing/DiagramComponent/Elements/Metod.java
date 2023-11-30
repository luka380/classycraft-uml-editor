package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enums.Atribut;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Metod extends ClassContent {

    public static final int NO = -1;
    public static final int ABSTRACT = 0;
    public static final int DEFAULT = 1;
    public static final int STATIC = 2;

    private List<Atribut> listOfAttributes;
    private AccessModifiers modifier;
    private String returnType;
    private String methodName;
    private int otherModifier = NO;

    public Metod(List<Atribut> listOfAttributes, AccessModifiers modifier, String returnType, String methodName, int otherModifier) {
        this.listOfAttributes = listOfAttributes;
        this.modifier = modifier;
        this.returnType = returnType;
        this.methodName = methodName;
        this.otherModifier = otherModifier;
    }

    private String getOtherModifiers() {
        switch (otherModifier) {
            case -1:
                return "";
            case 0:
                return "abstract";
            case 1:
                return "default";
            case 2:
                return "static";
        }
        return "";
    }

    @Override
    public String toString() {
        return modifier.name().toLowerCase() + " " + getOtherModifiers() + " " + methodName + " (" + getMethodString();
    }

    public String getMethodString() {
        StringBuilder result = new StringBuilder(methodName + " (");
        for (Atribut at : listOfAttributes) {
            result.append(" ").append(at.getType()).append(", ");
        }
        result.delete(result.length() - 3, result.length() - 1);
        result.append(") : ").append(returnType);
        return result.toString();
    }
}
