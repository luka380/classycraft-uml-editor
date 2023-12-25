package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class Atribut extends ClassContent {
    @JsonProperty
    private String name;
    @JsonProperty
    private String type;
    @JsonProperty
    private AccessModifiers modifier;
    @JsonProperty
    private boolean isStatic;

    @JsonCreator
    public Atribut(@JsonProperty("name") String name,
                   @JsonProperty("type") String type,
                   @JsonProperty("modifier") AccessModifiers modifier,
                   @JsonProperty("isStatic") boolean isStatic) {
        this.name = name;
        this.type = type;
        this.modifier = modifier;
        this.isStatic = isStatic;
    }

    public Atribut(Atribut atribut) {
        this.name = atribut.name;
        this.type = atribut.type;
        this.modifier = atribut.modifier;
        this.isStatic = atribut.isStatic;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder().append(type).append(" ").append(name);
        return result.toString();//TODO MAKE A METHOD FOR DISPLAING AS STRING GENERALY OR IN CLASS
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Atribut) {
            Atribut atr = (Atribut) obj;
            return this.name.equals(atr.getName())
                    && this.type.equals(atr.getType())
                    && this.modifier.equals(atr.modifier)
                    && this.isStatic == atr.isStatic;
        }
        return false;
    }
}
