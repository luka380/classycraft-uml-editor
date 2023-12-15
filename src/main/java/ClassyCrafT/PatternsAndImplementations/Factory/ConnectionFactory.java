package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.view.StateViews.ConnectionMenu;
import ClassyCrafT.gui.swing.view.StateViews.InterfaceMenu;

import javax.swing.*;
import java.util.Optional;

public class ConnectionFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        Optional<Connection> node = ConnectionMenu.show(null);
        return node.orElse(null);
    }

    private JPanel getView() {
        return new JPanel();
    }
}
