package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.util.List;

@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class CPackage extends CTreeNodeComposite implements CNodeI {
    public CPackage(String name) {
        super(name);
    }

    @JsonCreator
    public CPackage(@JsonProperty("name") String name, @JsonProperty("children") List<CTreeNode> children) {
        super(name, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CPackage))
            return false;

        return this.name.equals(((CPackage) obj).name);
    }

    @Override
    public void build() {

    }
}