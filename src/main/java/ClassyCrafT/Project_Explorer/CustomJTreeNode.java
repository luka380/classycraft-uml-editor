package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.AbstractComponent;
import ClassyCrafT.Patterns.Composite.Composite;

import javax.swing.event.TreeModelListener;
import javax.swing.tree.TreePath;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public abstract class CustomJTreeNode extends AbstractComponent<CustomJTreeNode> implements PComponent, Composite<CustomJTreeNode> {

    public String name;
    public File file;
    protected List<CustomJTreeNode> children;

    public CustomJTreeNode() {
    }

    public CustomJTreeNode(String name) {
        this.name = name;
        children = new ArrayList<>();
    }

    @Override
    public void addChild(CustomJTreeNode newChild) {
        children.add(newChild);
        newChild.parent = this;
    }

    @Override
    public void addChildren(List<CustomJTreeNode> newChildren) {
        children.addAll(newChildren);
        for (CustomJTreeNode child: newChildren) {
            child.parent = this;
        }
    }

    @Override
    public void removeChildren(CustomJTreeNode childToRemove) {
        children.remove(childToRemove);
    }

    @Override
    public CustomJTreeNode getParent() {
        return this.parent;
    }

    @Override
    public List<CustomJTreeNode> getChildren() {
        return children;
    }

    @Override
    public String getLocation() {

        String location = "";
        CustomJTreeNode temp = this.parent;

        if (temp != null)
            location += temp.getLocation();

        location += "/" + name;

        return location;
    }

    @Override
    public Optional<CustomJTreeNode> search(Function<CustomJTreeNode, Boolean> requirement) {

        CustomJTreeNode target = null;

        if (requirement.apply(this))
            return Optional.of(this);

        List<CustomJTreeNode> list = this.getChildren();

        if (list != null)
            for (CustomJTreeNode pc : list) {
                target = pc.search(requirement).orElse(target);
            }

        return Optional.ofNullable(target);
    }

    @Override
    public void changeParent(CustomJTreeNode newParent) {
        this.parent.getChildren().remove(this);
        newParent.addChild(this);
    }

    @Override
    public Optional<CustomJTreeNode> getComponentByName(String Name) {
        CustomJTreeNode myparent = this;

        while (myparent.parent != null) {
            myparent = myparent.getParent();
        }

        return myparent.search(t -> t.name.equals(Name));
    }

    @Override
    public Object getRoot() {
        if (this.parent == null)
            return this;

        CustomJTreeNode pc = this.parent;
        while (pc.parent != null) {
            pc = pc.parent;
        }
        return pc;
    }

    @Override
    public Object getChild(Object parent, int index) {
        if (index >= 0 && index < getChildCount(parent))
            return ((CustomJTreeNode) parent).getChildren().get(index);
        return null;
    }

    @Override
    public int getChildCount(Object parent) {
        if(((CustomJTreeNode) parent).getChildren() == null)
            return -1;
        return ((CustomJTreeNode) parent).getChildren().size();
    }

    @Override
    public boolean isLeaf(Object node) {
        CustomJTreeNode pa = (CustomJTreeNode) node;
        return pa instanceof Diagram || pa instanceof CustomFile;
    }

    @Override
    public void valueForPathChanged(TreePath path, Object newValue) {
        CustomJTreeModel aNode = (CustomJTreeModel) path.getLastPathComponent();

//        aNode.(newValue);
//        nodeChanged(aNode);
    }

    @Override
    public int getIndexOfChild(Object parent, Object child) {
        if (parent == null || child == null)
            return -1;

        CustomJTreeNode parent1 = (CustomJTreeNode) parent;
        CustomJTreeNode child1 = (CustomJTreeNode) child;

        return parent1.getChildren().contains(child1) ? parent1.children.indexOf(child1) : -1;
    }

    @Override
    public void addTreeModelListener(TreeModelListener l) {

    }

    @Override
    public void removeTreeModelListener(TreeModelListener l) {

    }
}