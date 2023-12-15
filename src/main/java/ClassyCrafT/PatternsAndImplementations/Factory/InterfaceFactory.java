package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.view.StateViews.InterfaceMenu;

import java.util.Optional;

public class InterfaceFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        Optional<Interfejs> node = InterfaceMenu.show(null);
        return node.orElse(null);
    }
}
