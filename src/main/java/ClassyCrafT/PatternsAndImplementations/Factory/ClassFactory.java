package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;

public class ClassFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        Klasa try1 = ClassMenu.show(null);
        return try1;
    }
}
