package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Parameter;
import java.awt.Window;
import java.util.List;
import java.util.Optional;
import javax.swing.JTextField;

/** Asks for a parameter. */
class ParameterDialog extends FormDialog<Parameter> {

    private final JTextField name;
    private final JTextField type;

    private ParameterDialog(Window owner, Optional<Parameter> old) {
        super(owner, old.isEmpty() ? "New parameter" : "Edit parameter", p -> { });
        name = named(new JTextField(old.map(Parameter::name).orElse(""), 20), "name");
        type = named(new JTextField(old.map(p -> p.type().toString()).orElse("String"), 20), "type");
    }

    static ListEditor<Parameter> listEditor(Window owner, List<Parameter> parameters) {
        return new ListEditor<>("Parameters", "parameter", parameters, old -> new ParameterDialog(owner, old).ask());
    }

    private Optional<Parameter> ask() {
        return ask(new FormPanel().addRow("Name:", name).addRow("Type:", type).fill());
    }

    @Override
    protected Parameter read() {
        return new Parameter(name.getText(), JavaType.parse(type.getText()));
    }
}
