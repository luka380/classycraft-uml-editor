package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.ClassContent;
import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Vector;

public class EnumMenu extends StateView<Enum> {

    private final JList<String> listOfValues;
    private final JButton addValue;
    private final JButton removeValue;
    private final JTextField nameField;

    protected EnumMenu(Enum obj) {
        super(obj);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.listOfValues = new JList<>(new Vector<>(copy.getValues()));
        this.nameField = new JTextField(copy.getName());

        this.listOfValues.setPreferredSize(listsSize);
        this.nameField.setPreferredSize(nameSize);

        this.addValue = new JButton("+");
        this.removeValue = new JButton("-");

        this.addValue.setPreferredSize(buttonsSize);
        this.removeValue.setPreferredSize(buttonsSize);

        listOfValues.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        listOfValues.setFixedCellWidth(400);

        JPanel ph1 = new JPanel();
        ph1.add(addValue);
        ph1.add(removeValue);

        listOfValues.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        initlisteners();

        add(nameField);
        add(Box.createVerticalStrut(25));
        add(listOfValues);
        add(ph1);
    }

    public static Optional<Enum> show(Enum e) {
        EnumMenu m = new EnumMenu(e);
        return startShowing(m, e, "Enum editor");
    }

    private void initlisteners() {
        nameField.getDocument().addDocumentListener((CDocListener) () -> copy.setName(nameField.getText()));

        listOfValues.addMouseListener((DoubleClickML) () -> {
            String old = listOfValues.getSelectedValue();
            String newS = JOptionPane.showInputDialog("Enter new value:");
            if(newS == null || newS.isEmpty())
                return;
            int index = copy.getValues().indexOf(old);
            copy.getValues().remove(old);
            copy.getValues().add(index, newS);
            listOfValues.setListData(new Vector<>(copy.getValues()));
            checkForSize();
        });

        addValue.addActionListener(e -> {
            String newS = JOptionPane.showInputDialog("Enter new value:");
            if(newS == null || newS.isEmpty())
                return;
            copy.getValues().add(newS);
            listOfValues.setListData(new Vector<>(copy.getValues()));
            checkForSize();
        });

        removeValue.addActionListener(e -> {
            copy.getValues().remove(listOfValues.getSelectedValue());
            listOfValues.setListData(new Vector<>(copy.getValues()));
            checkForSize();
        });
    }

    private void checkForSize() {
        for (String cc : copy.getValues()) {
            copy.longestString = Math.max(copy.longestString.length(), cc.length()) == cc.length() ? cc : copy.longestString;
        }
    }

    @Override
    Enum getDefaultValue() {
        return new Enum("NamePlaceholder", Color.BLACK, 5, "", null, new Dimension(0, 0), new Point(0, 0), AccessModifiers.DEFAULT, new ArrayList<>(), "");
    }

    @Override
    Enum getCopy(Enum obj) {
        return new Enum(obj);
    }
}
