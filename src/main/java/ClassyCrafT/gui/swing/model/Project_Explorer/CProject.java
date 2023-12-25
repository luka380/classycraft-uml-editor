package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.util.List;

@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class CProject extends CTreeNodeComposite implements CNodeI {

    @JsonProperty
    protected String projectCreator;

    public CProject(String name, String creator) {
        super(name);
        this.projectCreator = creator;
    }

    @JsonCreator
    public CProject(@JsonProperty("name") String name, @JsonProperty("children") List<CTreeNode> children, @JsonProperty("projectCreator") String projectCreator) {
        super(name, children);
        this.projectCreator = projectCreator;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CProject))
            return false;

        return this.name.equals(((CProject) obj).name);
    }

    public String getProjectCreator() {
        return projectCreator;
    }

    public void setProjectCreator(String newName) {
        this.projectCreator = newName;
        updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeValueChanged, newName));
    }

    @Override
    public void build() {

    }
}
