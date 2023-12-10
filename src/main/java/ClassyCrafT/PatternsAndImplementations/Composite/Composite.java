package ClassyCrafT.PatternsAndImplementations.Composite;

import java.util.List;

public interface Composite<T> extends Component<T> {

    void addChild(T newChild);

    void addChildren(List<T> newChildren);

    void removeChildren(T childToRemove);
}
