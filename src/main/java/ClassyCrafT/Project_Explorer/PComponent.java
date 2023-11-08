package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Component;

import javax.swing.tree.TreeNode;
import java.util.Optional;
import java.util.function.Function;

public interface PComponent extends Component<CJTreeNode>, TreeNode {
    String getLocation();

    Optional<CJTreeNode> getComponentByName(String Name);

    Optional<CJTreeNode> search(Function<CJTreeNode, Boolean> requirement);

    void changeParent(CJTreeNode newParent);

    default void doSomething(){
        return;
    }
}
