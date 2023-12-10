package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;

public class ClassMenu extends JPanel {

    public Klasa classObj;
    JList<Metod> methods;
    JList<Atribut> fields;
    JComboBox<AccessModifiers> accessModifiers;
    JTextField nameField;
    JButton addMethod;
    JButton addAttribute;
    JButton removeMethod;
    JButton removeAttribute;
    List<Metod> methodList;
    List<Atribut> fieldList;

    public ClassMenu(Klasa obj) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(500, 500));

        if (obj == null)
            classObj = new Klasa("DefaultName");
        classObj = obj;

        methodList = obj.getClassContents().
                stream().filter(p -> p instanceof Metod).
                map(p -> (Metod) p).
                collect(Collectors.toList());
        fieldList = obj.getClassContents().
                stream().filter(p -> p instanceof Atribut).
                map(p -> (Atribut) p).
                collect(Collectors.toList());

        Dimension nameSize = new Dimension(200, 25);
        Dimension listsSize = new Dimension(400, 200);
        Dimension buttonsSize = new Dimension(200, 25);

        this.methods = new JList<>(new Vector<>(methodList));
        this.fields = new JList<>(new Vector<>(fieldList));
        this.accessModifiers = new JComboBox<>(AccessModifiers.values());
        this.nameField = new JTextField(obj.getName());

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

        JPanel ph1 = new JPanel(new BoxLayout(null, BoxLayout.X_AXIS));
        ph1.setLayout(new BoxLayout(ph1, BoxLayout.X_AXIS));
        ph1.setPreferredSize(new Dimension(400, 50));
        ph1.add(addMethod);
        ph1.add(removeMethod);

        JPanel ph2 = new JPanel(new BoxLayout(null, BoxLayout.X_AXIS));
        ph2.setLayout(new BoxLayout(ph2, BoxLayout.X_AXIS));
        ph2.setPreferredSize(new Dimension(400, 50));
        ph2.add(addAttribute);
        ph2.add(removeAttribute);

        methods.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fields.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        listeners();

        add(nameField);
        add(accessModifiers);
        add(ph2);
        add(fields);
        add(ph1);
        add(methods);
    }

    public static ClassMenu show(Klasa k) {
        ClassMenu c = new ClassMenu(k);
        if (JOptionPane.showConfirmDialog(null, c, "Edit : ", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return null;
        return c;
    }

    private void listeners() {
        nameField.addActionListener(e -> classObj.setName(nameField.getText()));

        methods.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2)
                    return;

                methods.getSelectedValue();
                // show Method editor
            }
        });

        fields.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2)
                    return;

                fields.getSelectedValue();
                // show Attribute editor
            }
        });

        addMethod.addActionListener(e -> {
            // create new method
            //add it
        });

        removeMethod.addActionListener(e -> {
            classObj.getClassContents().remove(methods.getSelectedValue());
            methodList.remove(methods.getSelectedValue());
            methods.setListData(new Vector<>(methodList));
        });

        addAttribute.addActionListener(e -> {
            // create new attribute
            //add it
        });

        removeAttribute.addActionListener(e -> {
            classObj.getClassContents().remove(fields.getSelectedValue());
            fieldList.remove(fields.getSelectedValue());
            fields.setListData(new Vector<>(fieldList));
        });
    }
}
