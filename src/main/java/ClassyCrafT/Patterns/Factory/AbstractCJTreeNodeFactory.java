package ClassyCrafT.Patterns.Factory;

public abstract class AbstractCJTreeNodeFactory {
    public CJTreeNodeInt create(){
        CJTreeNodeInt node = createCustomJTreeNode();
        node.build();
        return node;
    }

    protected abstract CJTreeNodeInt createCustomJTreeNode();
}
