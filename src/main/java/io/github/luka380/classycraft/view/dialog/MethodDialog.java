package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.awt.Window;
import java.util.List;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Asks for a method. Classes and interfaces allow different modifiers. */
class MethodDialog extends FormDialog<Method> {

    private final JTextField name;
    private final JTextField returnType;
    private final JComboBox<Visibility> visibility = named(new JComboBox<>(Visibility.values()), "visibility");
    private final JComboBox<MethodKind> kind;
    private final ListEditor<Parameter> parameters;
    private final boolean inInterface;

    MethodDialog(Window owner, InterclassType place, Optional<Method> old) {
        super(owner, old.isEmpty() ? "New method" : "Edit method", m -> { });
        inInterface = place == InterclassType.INTERFACE;
        kind = named(new JComboBox<>(inInterface
                ? new MethodKind[] {MethodKind.ABSTRACT, MethodKind.DEFAULT, MethodKind.STATIC}
                : new MethodKind[] {MethodKind.NORMAL, MethodKind.ABSTRACT, MethodKind.STATIC}), "kind");
        name = named(new JTextField(old.map(Method::getName).orElse(""), 20), "name");
        returnType = named(new JTextField(old.map(m -> m.getReturnType().toString()).orElse("void"), 20), "type");
        visibility.setSelectedItem(old.map(Method::getVisibility).orElse(Visibility.PUBLIC));
        old.map(Method::getKind).ifPresent(kind::setSelectedItem);
        parameters = ParameterDialog.listEditor(this, old.map(Method::getParameters).orElse(List.of()));
    }

    Optional<Method> ask() {
        FormPanel form = new FormPanel().addRow("Name:", name).addRow("Return type:", returnType);
        if (!inInterface) {
            form.addRow("Visibility:", visibility);
        }
        return ask(form.addRow("Kind:", kind).addWide(parameters, 1));
    }

    @Override
    protected Method read() {
        return new Method(inInterface ? Visibility.PUBLIC : (Visibility) visibility.getSelectedItem(),
                name.getText(), JavaType.parseReturnType(returnType.getText()),
                (MethodKind) kind.getSelectedItem(), parameters.getValues());
    }
}
