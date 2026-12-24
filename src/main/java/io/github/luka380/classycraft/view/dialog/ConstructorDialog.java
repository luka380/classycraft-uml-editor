package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.awt.Window;
import java.util.List;
import java.util.Optional;
import javax.swing.JComboBox;

/** Asks for a constructor of a class. */
class ConstructorDialog extends FormDialog<Constructor> {

    private final JComboBox<Visibility> visibility = named(new JComboBox<>(Visibility.values()), "visibility");
    private final ListEditor<Parameter> parameters;

    ConstructorDialog(Window owner, Optional<Constructor> old) {
        super(owner, old.isEmpty() ? "New constructor" : "Edit constructor", c -> { });
        visibility.setSelectedItem(old.map(Constructor::getVisibility).orElse(Visibility.PUBLIC));
        parameters = ParameterDialog.listEditor(this, old.map(Constructor::getParameters).orElse(List.of()));
    }

    Optional<Constructor> ask() {
        return ask(new FormPanel().addRow("Visibility:", visibility).addWide(parameters, 1));
    }

    @Override
    protected Constructor read() {
        return new Constructor((Visibility) visibility.getSelectedItem(), parameters.getValues());
    }
}
