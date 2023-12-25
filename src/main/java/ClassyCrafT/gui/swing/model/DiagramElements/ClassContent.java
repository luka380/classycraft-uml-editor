package ClassyCrafT.gui.swing.model.DiagramElements;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Atribut.class, name = "Atribut"),
        @JsonSubTypes.Type(value = Metod.class, name = "Metod"),
})
public abstract class ClassContent {
}
