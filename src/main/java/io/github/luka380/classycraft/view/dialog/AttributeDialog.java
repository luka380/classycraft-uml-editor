package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.awt.Window;
import java.util.Optional;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Asks for an attribute of a class. */
class AttributeDialog extends FormDialog<Attribute> {

    private final JTextField name;
    private final JTextField type;
    private final JComboBox<Visibility> visibility = named(new JComboBox<>(Visibility.values()), "visibility");
    private final JCheckBox isStatic = named(new JCheckBox("static"), "static");

    AttributeDialog(Window owner, Optional<Attribute> old) {
        super(owner, old.isEmpty() ? "New attribute" : "Edit attribute", a -> { });
        name = named(new JTextField(old.map(Attribute::getName).orElse(""), 20), "name");
        type = named(new JTextField(old.map(a -> a.getType().toString()).orElse("String"), 20), "type");
        visibility.setSelectedItem(old.map(Attribute::getVisibility).orElse(Visibility.PRIVATE));
        isStatic.setSelected(old.map(Attribute::isStatic).orElse(false));
    }

    Optional<Attribute> ask() {
        return ask(new FormPanel().addRow("Name:", name).addRow("Type:", type)
                .addRow("Visibility:", visibility).addRow("", isStatic).fill());
    }

    @Override
    protected Attribute read() {
        return new Attribute((Visibility) visibility.getSelectedItem(), name.getText(),
                JavaType.parse(type.getText()), isStatic.isSelected());
    }
}
