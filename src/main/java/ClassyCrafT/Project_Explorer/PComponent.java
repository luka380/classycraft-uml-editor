package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Component;

import javax.swing.tree.TreeModel;
import java.util.Optional;
import java.util.function.Function;

public interface PComponent extends Component<CustomJTreeNode>, TreeModel {
    String getLocation();

    Optional<CustomJTreeNode> getComponentByName(String Name);

    Optional<CustomJTreeNode> search(Function<CustomJTreeNode, Boolean> requirement);

    void changeParent(CustomJTreeNode newParent);

    default void doSomething(){
        return;
    }
}
