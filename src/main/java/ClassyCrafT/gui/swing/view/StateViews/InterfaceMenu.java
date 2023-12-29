package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Vector;

public class InterfaceMenu extends StateView<Interfejs> {
    private final JList<Metod> methods;
    private final JComboBox<AccessModifiers> accessModifiers;
    private final JTextField nameField;
    private final JButton addMethod;
    private final JButton removeMethod;

    protected InterfaceMenu(Interfejs obj) {
        super(obj);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.methods = new JList<>(new Vector<>(copy.getListOfMethods()));
        this.accessModifiers = new JComboBox<>(AccessModifiers.values());
        this.accessModifiers.setSelectedItem(copy.getVisibility());
        this.nameField = new JTextField(copy.getName());

        this.methods.setPreferredSize(listsSize);
        this.accessModifiers.setPreferredSize(nameSize);
        this.nameField.setPreferredSize(nameSize);

        this.addMethod = new JButton("+");
        this.removeMethod = new JButton("-");

        this.addMethod.setPreferredSize(buttonsSize);
        this.removeMethod.setPreferredSize(buttonsSize);

        methods.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        methods.setFixedCellWidth(400);

        JPanel ph2 = new JPanel();
        ph2.add(addMethod);
        ph2.add(removeMethod);

        methods.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        initlisteners();

        add(nameField);
        add(accessModifiers);
        add(Box.createVerticalStrut(25));
        add(new JLabel("METHODS LIST:"));
        add(new JScrollPane(methods));
        add(ph2);
    }

    public static Optional<Interfejs> show(Interfejs e) {
        InterfaceMenu m = new InterfaceMenu(e);
        return startShowing(m, e, "Interface editor");
    }

    private void initlisteners() {
        nameField.getDocument().addDocumentListener((CDocListener) () -> copy.setName(nameField.getText()));

        methods.addMouseListener((DoubleClickML) () -> {
            Metod old = methods.getSelectedValue();
            MethodMenu.showForInterface(old).ifPresent(metod -> {
                int index = copy.getListOfMethods().indexOf(old);
                copy.getListOfMethods().remove(old);
                copy.getListOfMethods().add(index, metod);
                methods.setListData(new Vector<>(copy.getListOfMethods()));
            });
        });

        addMethod.addActionListener(e -> MethodMenu.showForInterface(null).ifPresent(metod -> {
            copy.getListOfMethods().add(metod);
            methods.setListData(new Vector<>(copy.getListOfMethods()));
        }));

        removeMethod.addActionListener(e -> {
            copy.getListOfMethods().remove(methods.getSelectedValue());
            methods.setListData(new Vector<>(copy.getListOfMethods()));
        });

        accessModifiers.addActionListener(e -> {
            copy.setVisibility((AccessModifiers) accessModifiers.getSelectedItem());
        });
    }

    @Override
    Interfejs getDefaultValue() {
        return new Interfejs("NamePlaceholder", Color.BLACK, 2, "", null, new Dimension(0, 0), new Point(0, 0), AccessModifiers.DEFAULT, new ArrayList<>());
    }

    @Override
    Interfejs getCopy(Interfejs obj) {
        return new Interfejs(obj);
    }
}
