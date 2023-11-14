package ClassyCrafT.Patterns.Factory;

public abstract class AbstractCJTreeNodeFactory {
    public CJTreeNodeInt create() {
        CJTreeNodeInt node = createCustomJTreeNode();
        if (node == null)
            return null;
        node.build();
        return node;
    }

    protected abstract CJTreeNodeInt createCustomJTreeNode();
}
