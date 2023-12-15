package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Vector;

public class MethodMenu extends StateView<Metod> {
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
        super(obj);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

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

        initlisteners();

        add(nameField);
        add(returnTypeField);
        add(otherModifiers);
        add(accessModifiers);
        add(Box.createVerticalStrut(25));
        add(fields);
        add(atrBtnsPanel);
    }

    public static Optional<Metod> showForInterface(Metod k) {
        MethodMenu c = new MethodMenu(k);
        c.addModList(List.of("", "default", "static"));
        c.accessModifiers.setVisible(false);

        return startShowing(c, k, "Method editor");
    }

    public static Optional<Metod> showForAbstractC(Metod k) {
        MethodMenu c = new MethodMenu(k);
        c.addModList(List.of("", "abstract", "static"));

        return startShowing(c, k, "Method editor");
    }

    public static Optional<Metod> showForClass(Metod k) {
        MethodMenu c = new MethodMenu(k);
        c.addModList(List.of("", "static"));

        return startShowing(c, k, "Method editor");
    }

    public void addModList(List<String> list) {
        othermodList.addAll(list);
        list.forEach(otherModifiers::addItem);
    }

    private void initlisteners() {
        nameField.getDocument().addDocumentListener((CDocListener) () -> copy.setMethodName(nameField.getText()));
        returnTypeField.getDocument().addDocumentListener((CDocListener) () -> copy.setReturnType(returnTypeField.getText()));

        fields.addMouseListener((DoubleClickML) () -> {
            Atribut old = fields.getSelectedValue();

            AttributeMenu.show(old, true).ifPresent(atribut -> {
                int index = copy.getListOfAttributes().indexOf(old);
                copy.getListOfAttributes().remove(old);
                copy.getListOfAttributes().add(index, atribut);
                fields.setListData(new Vector<>(copy.getListOfAttributes()));
            });
        });

        addAttribute.addActionListener(e -> {
            AttributeMenu.show(null, true).ifPresent(atribut -> {
                copy.getListOfAttributes().add(atribut);
                fields.setListData(new Vector<>(copy.getListOfAttributes()));
            });
        });

        removeAttribute.addActionListener(e -> {
            copy.getListOfAttributes().remove(fields.getSelectedValue());
            fields.setListData(new Vector<>(copy.getListOfAttributes()));
        });

        accessModifiers.addActionListener(e -> copy.setModifier((AccessModifiers) accessModifiers.getSelectedItem()));
        otherModifiers.addActionListener(e -> copy.setOtherModifier(getOtherModifier((String) otherModifiers.getSelectedItem())));
    }

    @Override
    Metod getDefaultValue() {
        return new Metod(new ArrayList<>(), AccessModifiers.DEFAULT, "ReturnTypePlaceholder", "NamePlaceholder", Metod.NO);
    }

    @Override
    Metod getCopy(Metod obj) {
        return new Metod(obj);
    }

    private int getOtherModifier(String modifier) {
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
