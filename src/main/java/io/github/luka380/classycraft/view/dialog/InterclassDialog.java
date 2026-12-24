package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.awt.Window;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** The editor for a class, an interface or an enum: everything about it in two tabs. */
class InterclassDialog extends FormDialog<Interclass> {

    private final Interclass original;
    private final JTextField name;
    private final JTextField typeParameters;
    private final JComboBox<Visibility> visibility =
            named(new JComboBox<>(new Visibility[] {Visibility.PUBLIC, Visibility.PACKAGE}), "visibility");
    private final JCheckBox isAbstract = named(new JCheckBox("abstract"), "abstract");
    private final JTextArea description;
    private final StylePanel style;
    private final JSpinner width;
    private final JSpinner height;
    private final JSpinner rotation;
    private ListEditor<Attribute> attributes;
    private ListEditor<Constructor> constructors;
    private ListEditor<Method> methods;
    private ListEditor<String> values;

    InterclassDialog(Window owner, String title, Interclass original, Consumer<Interclass> check) {
        super(owner, title, check);
        this.original = original;
        name = named(new JTextField(original.getName(), 24), "name");
        name.selectAll();
        typeParameters = named(new JTextField(String.join(", ", original.getTypeParameters()), 24), "type-parameters");
        typeParameters.setToolTipText("For a generic class, for example: K, V");
        visibility.setSelectedItem(original.getVisibility());
        description = named(new JTextArea(original.getDescription(), 3, 24), "description");
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        style = new StylePanel(original.getStyle(), true);
        width = spinner(original.getSize().width(), Limits.SIZE, "width");
        height = spinner(original.getSize().height(), Limits.SIZE, "height");
        rotation = spinner(original.getRotation(), 359, "rotation");
    }

    private static JSpinner spinner(int value, int maximum, String name) {
        return named(new JSpinner(new SpinnerNumberModel(value, 0, maximum, 1)), name);
    }

    Optional<Interclass> ask() {
        FormPanel members = new FormPanel().addRow("Name:", name).addRow("Visibility:", visibility);
        if (original.getType() != InterclassType.ENUM) {
            members.addRow("Type parameters:", typeParameters);
        }
        switch (original) {
            case UmlClass umlClass -> {
                isAbstract.setSelected(umlClass.isAbstractClass());
                members.addRow("", isAbstract);
                attributes = new ListEditor<>("Attributes", "attribute", umlClass.getAttributes(),
                        old -> new AttributeDialog(this, old).ask());
                constructors = new ListEditor<>("Constructors", "constructor", umlClass.getConstructors(),
                        old -> new ConstructorDialog(this, old).ask());
                methods = methodEditor(umlClass.getMethods());
                members.addWide(attributes, 1).addWide(constructors, 1).addWide(methods, 1);
            }
            case UmlInterface umlInterface -> {
                methods = methodEditor(umlInterface.getMethods());
                members.addWide(methods, 1);
            }
            case UmlEnum umlEnum -> {
                values = new ListEditor<>("Values", "value", umlEnum.getValues(), old -> TextDialog.askLine(this,
                        "Enum value", "Name:", old.orElse(""), text -> Names.requireIdentifier(text, "value")));
                members.addWide(values, 1);
            }
            default -> throw new IllegalArgumentException("No editor for " + original.getKind());
        }
        FormPanel look = style.addRow("Least width:", width).addRow("Least height:", height)
                .addRow("Rotation in degrees:", rotation).addRow("Description:", new JScrollPane(description)).fill();
        JTabbedPane tabs = named(new JTabbedPane(), "editor-tabs");
        tabs.addTab("Members", members);
        tabs.addTab("Look and description", look);
        return ask(tabs);
    }

    private ListEditor<Method> methodEditor(List<Method> old) {
        return new ListEditor<>("Methods", "method", old,
                method -> new MethodDialog(this, original.getType(), method).ask());
    }

    @Override
    protected Interclass read() {
        Interclass result = original.copy();
        result.setName(name.getText());
        result.setVisibility((Visibility) visibility.getSelectedItem());
        result.setDescription(description.getText());
        result.setStyle(style.read());
        result.setSize(new Size((int) width.getValue(), (int) height.getValue()));
        result.setRotation((int) rotation.getValue());
        List<String> parameters = Arrays.stream(typeParameters.getText().split(",")).map(String::strip)
                .filter(p -> !p.isEmpty()).toList();
        switch (result) {
            case UmlClass umlClass -> {
                // The old members must not be checked against the new type parameters.
                umlClass.setMembers(false, List.of(), List.of(), List.of());
                umlClass.setTypeParameters(parameters);
                umlClass.setMembers(isAbstract.isSelected(), attributes.getValues(), constructors.getValues(),
                        methods.getValues());
            }
            case UmlInterface umlInterface -> {
                umlInterface.setMethods(List.of());
                umlInterface.setTypeParameters(parameters);
                umlInterface.setMethods(methods.getValues());
            }
            case UmlEnum umlEnum -> umlEnum.setValues(values.getValues());
            default -> throw new IllegalStateException("No editor for " + result.getKind());
        }
        return result;
    }
}
