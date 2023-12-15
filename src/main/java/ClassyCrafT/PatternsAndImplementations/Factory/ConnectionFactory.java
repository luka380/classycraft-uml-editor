package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.view.StateViews.ConnectionMenu;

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
