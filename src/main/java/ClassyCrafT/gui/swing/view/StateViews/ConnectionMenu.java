package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Vector;
import java.util.stream.Collectors;

public class ConnectionMenu extends StateView<Connection>{
    private final JTextField nameField;
    private final JComboBox<CPair> typeField;

    private ConnectionMenu(Connection obj) {
        super(obj);
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

        this.nameField = new JTextField(copy.getName());
        this.typeField = new JComboBox<>(new Vector<>(
                List.of(
                        new CPair("DEPENDENCY", ConnectionType.DEPENDENCY),
                        new CPair("GENERALIZATION", ConnectionType.GENERALIZATION),
                        new CPair("COMPOSITION", ConnectionType.COMPOSITION),
                        new CPair("AGGREGATION", ConnectionType.AGGREGATION)
        )));

        this.nameField.setPreferredSize(nameSize);
        this.typeField.setPreferredSize(nameSize);

        add(nameField);
        add(typeField);

        initListeners();
    }

    public static Optional<Connection> show(Connection k) {
        ConnectionMenu c = new ConnectionMenu(k);

        return startShowing(c, k, "Connection editor");
    }

    protected void initListeners() {
        nameField.getDocument().addDocumentListener((CDocListener) () -> copy.setName(nameField.getText()));
        typeField.addActionListener(e -> copy.type = ((CPair) typeField.getSelectedItem()).getRight());
    }

    @Override
    Connection getDefaultValue() {
        return new Connection("NamePlaceholder", Color.BLACK, 2, "", null, null, null, ConnectionType.NOTKNOWN);
    }

    @Override
    Connection getCopy(Connection obj) {
        return new Connection(obj);
    }

    private static class CPair extends Pair<String, ConnectionType>{

        public CPair(String left, ConnectionType right) {
            super(left, right);
        }

        @Override
        public String toString() {
            return left;
        }
    }
}
