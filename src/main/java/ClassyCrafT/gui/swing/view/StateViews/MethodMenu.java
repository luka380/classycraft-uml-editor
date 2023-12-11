package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class MethodMenu extends JPanel {
    private final Metod copy;
    private final JList<Atribut> fields;
    private final JComboBox<AccessModifiers> accessModifiers;
    private final JComboBox<String> otherModifiers;
    private final JTextField nameField;
    private final JTextField returnTypeField;
    private final JButton addAttribute;
    private final JButton removeAttribute;
    private final JPanel atrBtnsPanel;
    private final List<String> othermodList;

    private MethodMenu(Metod obj) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        if (obj == null) copy = getDefaultMethod();
        else copy = new Metod(obj);

        othermodList = new ArrayList<>();

        Dimension nameSize = new Dimension(200, 25);
        Dimension listsSize = new Dimension(400, 200);
        Dimension buttonsSize = new Dimension(200, 25);

        this.fields = new JList<>(new Vector<>(copy.getListOfAttributes()));
        this.otherModifiers = new JComboBox<>(new Vector<>(othermodList));
        this.otherModifiers.setSelectedItem(copy.getOtherModifiers());
        this.accessModifiers = new JComboBox<>(AccessModifiers.values());
        this.accessModifiers.setSelectedItem(copy.getModifier());
        this.nameField = new JTextField(copy.getMethodName());
        this.returnTypeField = new JTextField(copy.getReturnType());

        this.fields.setPreferredSize(listsSize);
        this.otherModifiers.setPreferredSize(nameSize);
        this.accessModifiers.setPreferredSize(nameSize);
        this.nameField.setPreferredSize(nameSize);
        this.returnTypeField.setPreferredSize(nameSize);

        this.addAttribute = new JButton("+");
        this.removeAttribute = new JButton("-");

        this.addAttribute.setPreferredSize(buttonsSize);
        this.removeAttribute.setPreferredSize(buttonsSize);

        fields.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        fields.setFixedCellWidth(400);

        atrBtnsPanel = new JPanel();
        atrBtnsPanel.add(addAttribute);
        atrBtnsPanel.add(removeAttribute);

        fields.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        listeners();

        add(nameField);
        add(returnTypeField);
        add(accessModifiers);
        add(Box.createVerticalStrut(25));
        add(fields);
        add(atrBtnsPanel);
    }

    private static Metod show(MethodMenu c) {
        if (JOptionPane.showConfirmDialog(null, c, "Method editor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return null;
        return c.copy;
    }

    public static Metod showForInterface(Metod k) {
        MethodMenu c = new MethodMenu(k);
        c.othermodList.addAll(List.of("", "default", "static"));

        return show(c);
    }

    public static Metod showForAbstractC(Metod k) {
        MethodMenu c = new MethodMenu(k);
        c.othermodList.addAll(List.of("", "abstract", "static"));

        return show(c);
    }

    public static Metod showForClass(Metod k) {
        MethodMenu c = new MethodMenu(k);
        c.othermodList.addAll(List.of("", "static"));

        return show(c);
    }

    private void listeners() {
        nameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                copy.setMethodName(nameField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                copy.setMethodName(nameField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                copy.setMethodName(nameField.getText());
            }
        });

        returnTypeField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                copy.setReturnType(returnTypeField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                copy.setReturnType(returnTypeField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                copy.setReturnType(returnTypeField.getText());
            }
        });

        fields.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;

                Atribut old = fields.getSelectedValue();
                Atribut newAtr = AttributeMenu.show(old, true);

                if (newAtr == null) return;

                int index = copy.getListOfAttributes().indexOf(old);
                copy.getListOfAttributes().remove(old);
                copy.getListOfAttributes().add(index, newAtr);
                fields.setListData(new Vector<>(copy.getListOfAttributes()));
            }
        });

        addAttribute.addActionListener(e -> {
            Atribut at = AttributeMenu.show(null, true);
            if (at == null) return;

            copy.getListOfAttributes().add(at);
            fields.setListData(new Vector<>(copy.getListOfAttributes()));
        });

        removeAttribute.addActionListener(e -> {
            copy.getListOfAttributes().remove(fields.getSelectedValue());
            fields.setListData(new Vector<>(copy.getListOfAttributes()));
        });

        accessModifiers.addActionListener(e -> copy.setModifier((AccessModifiers) accessModifiers.getSelectedItem()));
        otherModifiers.addActionListener(e -> copy.setOtherModifier(getOtherModifier((String) otherModifiers.getSelectedItem())));
    }

    private Metod getDefaultMethod() {
        return new Metod(new ArrayList<>(), AccessModifiers.DEFAULT, "ReturnTypePlaceholder", "NamePlaceholder", Metod.NO);
    }

    private int getOtherModifier(String modifier){
        switch (modifier) {
            case "":
                return -1;
            case "abstract":
                return 0;
            case "default":
                return 1;
            case "static":
                return 2;
        }
        return 0;
    }
}
