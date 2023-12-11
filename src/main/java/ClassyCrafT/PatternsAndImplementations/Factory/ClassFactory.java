package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;

import java.util.Optional;

public class ClassFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        Optional<Klasa> node = ClassMenu.show(null);
        return node.orElse(null);
    }
}
