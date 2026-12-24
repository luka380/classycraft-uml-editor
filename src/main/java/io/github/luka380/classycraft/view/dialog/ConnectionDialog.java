package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Visibility;
import io.github.luka380.classycraft.repository.factory.ElementFactory;
import java.awt.Component;
import java.awt.Window;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JTextField;

/** The editor for a connection: its type, its ends and the attribute that it becomes. */
class ConnectionDialog extends FormDialog<Connection> {

    private final Connection original;
    private final ElementFactory factory;
    private final JComboBox<ConnectionType> type = named(new JComboBox<>(ConnectionType.values()), "type");
    private final JComboBox<Interclass> from;
    private final JComboBox<Interclass> to;
    private final JTextField label;
    private final JTextField typeArguments;
    private final JTextField attribute = named(new JTextField(20), "attribute");
    private final JComboBox<Visibility> visibility = named(new JComboBox<>(Visibility.values()), "visibility");
    private final JComboBox<Multiplicity> multiplicity =
            named(new JComboBox<>(Multiplicity.values()), "multiplicity");
    private final JTextField description;
    private final StylePanel style;

    ConnectionDialog(Window owner, String title, Connection original, List<Interclass> boxes,
                     ElementFactory factory, Consumer<Connection> check) {
        super(owner, title, check);
        this.original = original;
        this.factory = factory;
        from = named(boxChooser(boxes, original.getFrom()), "from");
        to = named(boxChooser(boxes, original.getTo()), "to");
        label = named(new JTextField(original.getName(), 20), "label");
        typeArguments = named(new JTextField(JavaType.join(original.getTypeArguments()), 20), "type-arguments");
        typeArguments.setToolTipText("If the target is generic, for example: String, Order");
        description = named(new JTextField(original.getDescription().replace('\n', ' '), 20), "description");
        style = new StylePanel(original.getStyle(), false);
        type.setSelectedItem(original.getType());
        visibility.setSelectedItem(Visibility.PRIVATE);
        if (original instanceof Association association) {
            attribute.setText(association.getAttributeName());
            visibility.setSelectedItem(association.getAttributeVisibility());
            multiplicity.setSelectedItem(association.getMultiplicity());
        }
        type.addActionListener(e -> showFieldsForType());
        showFieldsForType();
    }

    private static JComboBox<Interclass> boxChooser(List<Interclass> boxes, Interclass selected) {
        JComboBox<Interclass> chooser = new JComboBox<>(boxes.toArray(Interclass[]::new));
        chooser.setSelectedItem(selected);
        chooser.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean focused) {
                String text = value instanceof Interclass box ? box.getDisplayName() : "";
                return super.getListCellRendererComponent(list, text, index, isSelected, focused);
            }
        });
        return chooser;
    }

    private void showFieldsForType() {
        boolean isAssociation = ((ConnectionType) type.getSelectedItem()).isAssociation();
        attribute.setEnabled(isAssociation);
        visibility.setEnabled(isAssociation);
        multiplicity.setEnabled(isAssociation);
    }

    Optional<Connection> ask() {
        FormPanel form = new FormPanel().addRow("Type:", type).addRow("From:", from).addRow("To:", to)
                .addRow("Attribute name:", attribute).addRow("Attribute visibility:", visibility)
                .addRow("Number of objects:", multiplicity).addRow("Type arguments:", typeArguments)
                .addRow("Label:", label).addRow("Description:", description).addWide(style, 0).fill();
        return ask(form);
    }

    @Override
    protected Connection read() {
        ConnectionType newType = (ConnectionType) type.getSelectedItem();
        Connection result = factory.createConnection(newType, (Interclass) from.getSelectedItem(),
                (Interclass) to.getSelectedItem());
        result.setName(label.getText());
        result.setDescription(description.getText());
        result.setTypeArguments(JavaType.parseList(typeArguments.getText()));
        result.setStyle(style.read());
        if (result instanceof Association association) {
            association.setAttribute((Visibility) visibility.getSelectedItem(), attribute.getText(),
                    (Multiplicity) multiplicity.getSelectedItem());
        }
        return result;
    }
}
