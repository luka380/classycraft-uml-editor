package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@class")
public abstract class CTreeNodeComposite extends CTreeNode {
    @JsonProperty
    public List<CTreeNode> children;

    public CTreeNodeComposite(String name) {
        super(name);
        children = new ArrayList<>();
    }

    @JsonCreator
    public CTreeNodeComposite(@JsonProperty("name") String name, @JsonProperty("children") List<CTreeNode> children) {
        super(name);
        this.children = children;
        CTreeNode thisAndThat = this;
        children.forEach(c -> c.parent = thisAndThat);
    }

    public void addChild(CTreeNode node) {
        if (children.contains(node))
            return;
        children.add(node);
        node.parent = this;
        updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeChildAdded, node));
    }

    public void removeChild(CTreeNode node) {
        if (!children.isEmpty()) {
            children.remove(node);
            node.parent = null;
            updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeChildRemoved, node));
        }
    }
}
