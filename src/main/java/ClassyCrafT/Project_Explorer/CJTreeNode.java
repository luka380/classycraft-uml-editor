package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.AbstractComponent;
import ClassyCrafT.Patterns.Composite.Composite;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;
import java.io.File;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static javax.swing.tree.DefaultMutableTreeNode.EMPTY_ENUMERATION;

public abstract class CJTreeNode extends AbstractComponent<CJTreeNode> implements PComponent, Composite<CJTreeNode> {

    public String name;
    public File file;
    protected List<CJTreeNode> children;

    public CJTreeNode(String name) {
        this.name = name;
        children = new ArrayList<>();
    }

    @Override
    public TreeNode getChildAt(int childIndex) {
        if(isLeaf())
            return null;

        return this.children.get(childIndex);
    }

    @Override
    public int getChildCount() {
        if(isLeaf())
            return 0;

        return this.children.size();
    }

    @Override
    public int getIndex(TreeNode node) {
        if(isLeaf())
            return -1;

        return this.children.indexOf((CJTreeNode) node);
    }

    @Override
    public Enumeration<? extends TreeNode> children() {
        return null;
    }

    @Override
    public void addChild(CJTreeNode newChild) {
        children.add(newChild);
        newChild.parent = this;
    }

    @Override
    public void addChildren(List<CJTreeNode> newChildren) {
        children.addAll(newChildren);
        for (CJTreeNode child: newChildren) {
            child.parent = this;
        }
    }

    @Override
    public void removeChildren(CJTreeNode childToRemove) {
        children.remove(childToRemove);
    }

    @Override
    public CJTreeNode getParent() {
        return this.parent;
    }

    @Override
    public List<CJTreeNode> getChildren() {
        return children;
    }

    @Override
    public String getLocation() {

        String location = "";
        CJTreeNode temp = this.parent;

        if (temp != null)
            location += temp.getLocation();

        location += "/" + name;

        return location;
    }

    @Override
    public Optional<CJTreeNode> search(Function<CJTreeNode, Boolean> requirement) {

        CJTreeNode target = null;

        if (requirement.apply(this))
            return Optional.of(this);

        List<CJTreeNode> list = this.getChildren();

        if (list != null)
            for (CJTreeNode pc : list) {
                target = pc.search(requirement).orElse(target);
            }

        return Optional.ofNullable(target);
    }

    @Override
    public void changeParent(CJTreeNode newParent) {
        this.parent.getChildren().remove(this);
        newParent.addChild(this);
    }

    @Override
    public Optional<CJTreeNode> getComponentByName(String Name) {
        CJTreeNode myparent = this;

        while (myparent.parent != null) {
            myparent = myparent.getParent();
        }

        return myparent.search(t -> t.name.equals(Name));
    }
}