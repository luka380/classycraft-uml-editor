package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class CTreeNodeComposite extends CTreeNode {

    public List<CTreeNode> children;

    public CTreeNodeComposite(String name) {
        super(name);
        children = new ArrayList<>();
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
