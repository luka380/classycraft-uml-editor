package ClassyCrafT.PatternsAndImplementations.Composite;


import java.util.List;

public interface Leaf<T> extends Component<T> {

    @Override
    default List<T> getChildren() {
        return null;
    }
}
