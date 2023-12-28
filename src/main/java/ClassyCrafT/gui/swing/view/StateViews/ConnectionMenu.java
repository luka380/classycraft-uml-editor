package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.Vector;

public class ConnectionMenu extends StateView<Connection> {
    private final JTextField nameField;
    private final JComboBox<CPair> typeField;
    private final JLabel attributeField;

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
        this.attributeField = new JLabel();

        this.nameField.setPreferredSize(nameSize);
        this.typeField.setPreferredSize(nameSize);
        this.attributeField.setPreferredSize(nameSize);

        //TODO SET SELECTED ITEM

        add(nameField);
        add(typeField);
        add(attributeField);

        initListeners();
    }

    public static Optional<Connection> show(Connection k) {
        ConnectionMenu c = new ConnectionMenu(k);

        return startShowing(c, k, "Connection editor");
    }

    protected void initListeners() {
        nameField.getDocument().addDocumentListener((CDocListener) () -> copy.setName(nameField.getText()));
        typeField.addActionListener(e -> copy.type = ((CPair) typeField.getSelectedItem()).getRight());
        typeField.addActionListener(e -> {
            ConnectionType type = ((CPair) typeField.getSelectedItem()).getRight();
            if (type == ConnectionType.AGGREGATION || type == ConnectionType.COMPOSITION) {
                attributeField.setEnabled(true);
                attributeField.setText("Double click to add attribute to connection");
                return;
            }
            copy.attribute = null;
            attributeField.setEnabled(false);
            attributeField.setText("");
        });
        attributeField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    AttributeMenu.show(copy.attribute).ifPresent(t -> {
                        copy.attribute = t;
                        attributeField.setText("Attribute: " + t);
                    });
                }
            }
        });
    }

    @Override
    Connection getDefaultValue() {
        return new Connection("NamePlaceholder", Color.BLACK, 2, "", null, null, null, ConnectionType.NOTKNOWN, null);
    }

    @Override
    Connection getCopy(Connection obj) {
        return new Connection(obj);
    }

    private static class CPair extends Pair<String, ConnectionType> {

        public CPair(String left, ConnectionType right) {
            super(left, right);
        }

        @Override
        public String toString() {
            return left;
        }
    }
}
