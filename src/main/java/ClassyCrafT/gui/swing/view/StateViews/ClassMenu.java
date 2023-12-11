package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.ClassContent;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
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
import java.util.stream.Collectors;

public class ClassMenu extends JPanel {

    private final Klasa copy;
    JList<Metod> methods;
    JList<Atribut> fields;
    JComboBox<AccessModifiers> accessModifiers;
    JTextField nameField;
    JButton addMethod;
    JButton addAttribute;
    JButton removeMethod;
    JButton removeAttribute;

    public ClassMenu(Klasa obj) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        if (obj == null) copy = getDefaultClass();
        else copy = getCopy(obj);

        Dimension nameSize = new Dimension(200, 25);
        Dimension listsSize = new Dimension(400, 200);
        Dimension buttonsSize = new Dimension(200, 25);

        this.methods = new JList<>(new Vector<>(getMethods()));
        this.fields = new JList<>(new Vector<>(getFields()));
        this.accessModifiers = new JComboBox<>(AccessModifiers.values());
        this.nameField = new JTextField(copy.getName());

        this.methods.setPreferredSize(listsSize);
        this.fields.setPreferredSize(listsSize);
        this.accessModifiers.setPreferredSize(nameSize);
        this.nameField.setPreferredSize(nameSize);

        this.addMethod = new JButton("+");
        this.addAttribute = new JButton("+");
        this.removeMethod = new JButton("-");
        this.removeAttribute = new JButton("-");

        this.addMethod.setPreferredSize(buttonsSize);
        this.addAttribute.setPreferredSize(buttonsSize);
        this.removeMethod.setPreferredSize(buttonsSize);
        this.removeAttribute.setPreferredSize(buttonsSize);

        methods.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        fields.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        methods.setFixedCellWidth(400);
        fields.setFixedCellWidth(400);

        JPanel ph1 = new JPanel();
        ph1.add(addMethod);
        ph1.add(removeMethod);

        JPanel ph2 = new JPanel();
        ph2.add(addAttribute);
        ph2.add(removeAttribute);

        methods.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fields.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        listeners();

        JLabel att = new JLabel("ATTRIBUTE LIST:");
        JLabel met = new JLabel("METHOD LIST:");
        att.setAlignmentX(LEFT_ALIGNMENT);

        add(nameField);
        add(accessModifiers);
        add(Box.createVerticalStrut(25));
        add(att);
        add(fields);
        add(ph2);
        add(Box.createVerticalStrut(25));
        add(met);
        add(methods);
        add(ph1);
    }

    private void checkForSize() {
        for (ClassContent cc : copy.getClassContents()) {
            copy.longestString = Math.max(copy.longestString.length(), cc.toString().length()) == cc.toString().length() ? cc.toString() : copy.longestString;
        }
    }

    private List<Atribut> getFields() {
        return copy.getClassContents().stream().filter(p -> p instanceof Atribut).map(p -> (Atribut) p).collect(Collectors.toList());
    }

    public static Klasa show(Klasa k) {
        ClassMenu c = new ClassMenu(k);
        if (JOptionPane.showConfirmDialog(null, c, "Class editor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return null;
        return c.copy;
    }

    private List<Metod> getMethods() {
        return copy.getClassContents().stream().filter(p -> p instanceof Metod).map(p -> (Metod) p).collect(Collectors.toList());
    }

    private Klasa getCopy(Klasa obj) {
        return new Klasa(obj.getName(), obj.getPaint(), obj.getStroke(), obj.getDescription(), obj.getParent(), new Dimension(obj.getSize()), new Point(obj.getPosition()), obj.getVisibility(), getCopyOfAttributes(obj.getClassContents()), obj.longestString);
    }

    private Klasa getDefaultClass() {
        return new Klasa("NamePlaceholder", Color.BLACK, 2, "", null, new Dimension(0, 0), new Point(0, 0), AccessModifiers.PUBLIC, new ArrayList<>(), "");
    }

    private List<ClassContent> getCopyOfAttributes(List<ClassContent> originalList) {
        List<ClassContent> copy = new ArrayList<>();
        for (ClassContent cc : originalList) {
            if (cc instanceof Metod) {
                Metod m = (Metod) cc;
                copy.add(new Metod(m));
            } else {
                Atribut a = (Atribut) cc;
                copy.add(new Atribut(a));
            }
        }
        return copy;
    }

    private void listeners() {
        nameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                copy.setName(nameField.getText());
                checkForSize();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                copy.setName(nameField.getText());
                checkForSize();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                copy.setName(nameField.getText());
                checkForSize();
            }
        });

        methods.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;

                Metod old = methods.getSelectedValue();
                Metod newAtr = MethodMenu.showForClass(old);

                if (newAtr == null) return;

                int index = copy.getClassContents().indexOf(old);
                copy.getClassContents().remove(old);
                copy.getClassContents().add(index, newAtr);
                methods.setListData(new Vector<>(getMethods()));
                checkForSize();
            }
        });

        fields.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;

                Atribut old = fields.getSelectedValue();
                Atribut newAtr = AttributeMenu.show(old);

                if (newAtr == null) return;

                int index = copy.getClassContents().indexOf(old);
                copy.getClassContents().remove(old);
                copy.getClassContents().add(index, newAtr);
                fields.setListData(new Vector<>(getFields()));
                checkForSize();
            }
        });

        addMethod.addActionListener(e -> {
            Metod at = MethodMenu.showForClass(null);
            if (at == null) return;

            copy.getClassContents().add(at);
            methods.setListData(new Vector<>(getMethods()));
            checkForSize();
        });

        addAttribute.addActionListener(e -> {
            Atribut at = AttributeMenu.show(null);
            if (at == null) return;

            copy.getClassContents().add(at);
            fields.setListData(new Vector<>(getFields()));
            checkForSize();
        });

        removeMethod.addActionListener(e -> {
            copy.getClassContents().remove(methods.getSelectedValue());
            methods.setListData(new Vector<>(getMethods()));
            checkForSize();
        });

        removeAttribute.addActionListener(e -> {
            copy.getClassContents().remove(fields.getSelectedValue());
            fields.setListData(new Vector<>(getFields()));
            checkForSize();
        });
    }
}
