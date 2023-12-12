package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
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
    private int otherModifier;

    public Metod(List<Atribut> listOfAttributes, AccessModifiers modifier, String returnType, String methodName, int otherModifier) {
        this.listOfAttributes = listOfAttributes;
        this.modifier = modifier;
        this.returnType = returnType;
        this.methodName = methodName;
        this.otherModifier = otherModifier;
    }

    public Metod(Metod metod) {
        this.listOfAttributes = new ArrayList<>();
        for (Atribut at : metod.listOfAttributes)
            this.listOfAttributes.add(new Atribut(at));

        this.modifier = metod.modifier;
        this.returnType = metod.returnType;
        this.methodName = metod.methodName;
        this.otherModifier = metod.otherModifier;
    }

    public String getOtherModifiers() {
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
        return modifier.name().toLowerCase() + " " + getOtherModifiers() + " " + getMethodString();
    }

    public String getMethodString() {
        StringBuilder result = new StringBuilder(methodName + " (");
        for (Atribut at : listOfAttributes) {
            result.append(" ").append(at.getType()).append(", ");
        }
        result.delete(result.length() - 2, result.length() - 1);
        result.append(") : ").append(returnType);
        return result.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Metod) {
            Metod atr = (Metod) obj;
            return this.methodName.equals(atr.methodName)
                    && this.listOfAttributes.equals(atr.listOfAttributes)
                    && this.modifier.equals(atr.modifier)
                    && this.returnType.equals(atr.returnType)
                    && this.otherModifier == atr.otherModifier;
        }
        return false;
    }
}
