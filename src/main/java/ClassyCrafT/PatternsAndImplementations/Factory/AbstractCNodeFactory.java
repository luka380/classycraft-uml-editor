package ClassyCrafT.PatternsAndImplementations.Factory;

public abstract class AbstractCNodeFactory {
    public CNodeI create() {
        CNodeI node = createCNode();
        if (node == null)
            return null;
        node.build();
        return node;
    }

    protected abstract CNodeI createCNode();
}
