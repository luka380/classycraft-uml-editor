package ClassyCrafT.Project_Explorer;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class CTreeNodeComposite extends CTreeNode {

    protected List<CTreeNode> children;

    public CTreeNodeComposite(String name) {
        super(name);
        children = new ArrayList<>();
    }

    public void addChild(CTreeNode node){
        if(children.contains(node))
            return;
        children.add(node);
        node.parent = this;
    }

    public void removeChild(CTreeNode node){
        if(!children.isEmpty()) {
            children.remove(node);
            node.parent = null;
        }
    }
}
