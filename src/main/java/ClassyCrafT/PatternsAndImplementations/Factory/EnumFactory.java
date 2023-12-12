package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.view.StateViews.ClassMenu;
import ClassyCrafT.gui.swing.view.StateViews.EnumMenu;

import javax.swing.*;
import java.util.Optional;

public class EnumFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        Optional<Enum> node = EnumMenu.show(null);
        return node.orElse(null);
    }
}
