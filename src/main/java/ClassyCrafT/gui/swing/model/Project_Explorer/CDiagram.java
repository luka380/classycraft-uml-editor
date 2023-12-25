package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.util.List;

@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class CDiagram extends CTreeNodeComposite implements CNodeI {

    public CDiagram(String name) {
        super(name);
    }

    @JsonCreator
    public CDiagram(@JsonProperty("name") String name, @JsonProperty("children") List<CTreeNode> children) {
        super(name, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CDiagram))
            return false;

        if (!this.children.equals(((CDiagram) obj).children))
            return false;

        return this.name.equals(((CDiagram) obj).name);
    }

    @Override
    public void build() {

    }
}
