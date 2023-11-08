package ClassyCrafT.Patterns.Factory;

public abstract class AbstractCustomJTreeNodeFactory {
    public CustomJTreeNode create(){
        CustomJTreeNode node = createCustomJTreeNode();
        node.build();
        return node;
    }

    protected abstract CustomJTreeNode createCustomJTreeNode();
}
