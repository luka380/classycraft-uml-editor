package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.view.StateViews.EnumMenu;
import ClassyCrafT.gui.swing.view.StateViews.InterfaceMenu;

import javax.swing.*;
import java.util.Optional;

public class InterfaceFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        Optional<Interfejs> node = InterfaceMenu.show(null);
        return node.orElse(null);
    }
}
