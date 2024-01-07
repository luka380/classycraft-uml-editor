package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class Metod extends ClassContent {

    @JsonIgnore
    public static final int NO = -1;
    @JsonIgnore
    public static final int ABSTRACT = 0;
    @JsonIgnore
    public static final int DEFAULT = 1;
    @JsonIgnore
    public static final int STATIC = 2;

    @JsonProperty
    private List<Atribut> listOfAttributes;
    @JsonProperty
    private AccessModifiers modifier;
    @JsonProperty
    private String returnType;
    @JsonProperty
    private String methodName;
    @JsonProperty
    private int otherModifier;

    @JsonCreator
    public Metod(
            @JsonProperty("listOfAttributes") List<Atribut> listOfAttributes,
            @JsonProperty("modifier") AccessModifiers modifier,
            @JsonProperty("returnType") String returnType,
            @JsonProperty("methodName") String methodName,
            @JsonProperty("otherModifier") int otherModifier) {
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

    @JsonIgnore
    public String getOtherModifier() {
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

    @JsonIgnore
    public int getOtherModifierInt() {
        return otherModifier;
    }

    @Override
    public String toString() {
        return (modifier.equals(AccessModifiers.DEFAULT) ? "" : modifier.name().toLowerCase()) + " " + getOtherModifier() + " " + getMethodString();
    }

    @JsonIgnore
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
