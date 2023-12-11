package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class AttributeMenu extends JPanel {
    private final Atribut copy;
    private final JComboBox<AccessModifiers> accessModifiers;
    private final JComboBox<Boolean> isStatic;
    private final JTextField nameField;
    private final JTextField typeField;
    private final JPanel accPanel;
    private final JPanel typePanel;
    private final JPanel namePanel;
    private final JPanel staticPanel;

    private AttributeMenu(Atribut obj) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

        if (obj == null) copy = getDefaultAttribute();
        else copy = new Atribut(obj);

        Dimension nameSize = new Dimension(150, 25);

        this.accessModifiers = new JComboBox<>(AccessModifiers.values());
        this.accessModifiers.setSelectedItem(copy.getModifier());
        this.isStatic = new JComboBox<>(new Boolean[]{true, false});
        this.isStatic.setSelectedItem(copy.isStatic());
        this.nameField = new JTextField(copy.getName());
        this.typeField = new JTextField(copy.getType());

        this.accessModifiers.setPreferredSize(nameSize);
        this.nameField.setPreferredSize(nameSize);
        this.typeField.setPreferredSize(nameSize);

        listeners();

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

        add(typePanel);
        add(Box.createHorizontalStrut(10));
        add(accPanel);
        add(Box.createHorizontalStrut(10));
        add(namePanel);
        add(Box.createHorizontalStrut(10));
        add(staticPanel);
    }

    public static Atribut show(Atribut k) {
        return show(k, false);
    }

    public static Atribut show(Atribut k, boolean forMethod) {
        AttributeMenu c = new AttributeMenu(k);

        if(forMethod) {
            c.staticPanel.setVisible(false);
            c.accPanel.setVisible(false);
        }

        if (JOptionPane.showConfirmDialog(null, c, "Attribute Editor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return null;

        return c.copy;
    }

    private void listeners() {
        nameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                copy.setName(nameField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                copy.setName(nameField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                copy.setName(nameField.getText());
            }
        });
        typeField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                copy.setType(typeField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                copy.setType(typeField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                copy.setType(typeField.getText());
            }
        });

        accessModifiers.addActionListener(e -> copy.setModifier((AccessModifiers) accessModifiers.getSelectedItem()));
        isStatic.addActionListener(e -> copy.setStatic((Boolean) isStatic.getSelectedItem()));
    }

    private Atribut getDefaultAttribute() {
        return new Atribut("NamePlaceholder", "TypePlaceholder", AccessModifiers.DEFAULT, false);
    }
}
