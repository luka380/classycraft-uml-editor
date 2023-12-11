package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;

import javax.swing.*;
import java.util.Optional;

public class AttributeMenu extends StateView<Atribut> {
    private final JComboBox<AccessModifiers> accessModifiers;
    private final JComboBox<Boolean> isStatic;
    private final JTextField nameField;
    private final JTextField typeField;
    private final JPanel accPanel;
    private final JPanel typePanel;
    private final JPanel namePanel;
    private final JPanel staticPanel;

    private AttributeMenu(Atribut obj) {
        super(obj);
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

        this.accessModifiers = new JComboBox<>(AccessModifiers.values());
        this.accessModifiers.setSelectedItem(copy.getModifier());
        this.isStatic = new JComboBox<>(new Boolean[]{true, false});
        this.isStatic.setSelectedItem(copy.isStatic());
        this.nameField = new JTextField(copy.getName());
        this.typeField = new JTextField(copy.getType());

        this.accessModifiers.setPreferredSize(nameSize);
        this.nameField.setPreferredSize(nameSize);
        this.typeField.setPreferredSize(nameSize);

        accPanel = new JPanel();
        accPanel.setLayout(new BoxLayout(accPanel, BoxLayout.Y_AXIS));
        accPanel.add(new JLabel("Access modifier:"), Box.LEFT_ALIGNMENT);
        accPanel.add(accessModifiers);

        typePanel = new JPanel();
        typePanel.setLayout(new BoxLayout(typePanel, BoxLayout.Y_AXIS));
        typePanel.add(new JLabel("Type:"), Box.LEFT_ALIGNMENT);
        typePanel.add(typeField);

        namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.add(new JLabel("Name:"), Box.LEFT_ALIGNMENT);
        namePanel.add(nameField);

        staticPanel = new JPanel();
        staticPanel.setLayout(new BoxLayout(staticPanel, BoxLayout.Y_AXIS));
        staticPanel.add(new JLabel("Is static:"), Box.LEFT_ALIGNMENT);
        staticPanel.add(isStatic);

        initListeners();

        add(typePanel);
        add(Box.createHorizontalStrut(10));
        add(accPanel);
        add(Box.createHorizontalStrut(10));
        add(namePanel);
        add(Box.createHorizontalStrut(10));
        add(staticPanel);
    }

    public static Optional<Atribut> show(Atribut k) {
        return show(k, false);
    }

    public static Optional<Atribut> show(Atribut k, boolean forMethod) {
        AttributeMenu c = new AttributeMenu(k);

        if (forMethod) {
            c.staticPanel.setVisible(false);
            c.accPanel.setVisible(false);
        }

        return startShowing(c, k, "Attribute editor");
    }

    protected void initListeners() {
        nameField.getDocument().addDocumentListener((CDocListener) () -> copy.setName(nameField.getText()));
        typeField.getDocument().addDocumentListener((CDocListener) () -> copy.setType(typeField.getText()));
        accessModifiers.addActionListener(e -> copy.setModifier((AccessModifiers) accessModifiers.getSelectedItem()));
        isStatic.addActionListener(e -> copy.setStatic((Boolean) isStatic.getSelectedItem()));
    }

    @Override
    Atribut getDefaultValue() {
        return new Atribut("NamePlaceholder", "TypePlaceholder", AccessModifiers.DEFAULT, false);
    }

    @Override
    Atribut getCopy(Atribut obj) {
        return new Atribut(obj);
    }
}
