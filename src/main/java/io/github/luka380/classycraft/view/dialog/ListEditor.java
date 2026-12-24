package io.github.luka380.classycraft.view.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

/** A list whose entries can be added, edited, removed and moved. */
class ListEditor<T> extends JPanel {

    private final DefaultListModel<T> model = new DefaultListModel<>();
    private final JList<T> list = new JList<>(model);
    private final Function<Optional<T>, Optional<T>> editor;
    private final JButton edit;
    private final JButton remove;
    private final JButton up;
    private final JButton down;

    /**
     * @param name   starts the names of the buttons, for tests
     * @param editor asks the user for a new entry or, given an old one, for its replacement
     */
    ListEditor(String title, String name, List<T> values, Function<Optional<T>, Optional<T>> editor) {
        super(new BorderLayout(6, 0));
        this.editor = editor;
        setBorder(BorderFactory.createTitledBorder(title));
        model.addAll(values);
        list.setName(name + "-list");
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> refresh());
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && list.getSelectedIndex() >= 0) {
                    editSelected();
                }
            }
        });
        JButton add = FormDialog.button("Add", name + "-add", this::add);
        edit = FormDialog.button("Edit", name + "-edit", this::editSelected);
        remove = FormDialog.button("Remove", name + "-remove", this::removeSelected);
        up = FormDialog.button("Up", name + "-up", () -> move(-1));
        down = FormDialog.button("Down", name + "-down", () -> move(1));
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 3));
        List.of(add, edit, remove, up, down).forEach(buttons::add);
        JPanel side = new JPanel(new BorderLayout());
        side.add(buttons, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(380, 110));
        scroll.addMouseWheelListener(event -> {
            if (!scroll.getVerticalScrollBar().isVisible()) {
                // A short list has no use for the wheel, but the form around it can have one.
                getParent().dispatchEvent(SwingUtilities.convertMouseEvent(scroll, event, getParent()));
            }
        });
        add(scroll, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        refresh();
    }

    List<T> getValues() {
        return Collections.list(model.elements());
    }

    private void refresh() {
        int index = list.getSelectedIndex();
        edit.setEnabled(index >= 0);
        remove.setEnabled(index >= 0);
        up.setEnabled(index > 0);
        down.setEnabled(index >= 0 && index < model.size() - 1);
    }

    private void add() {
        editor.apply(Optional.empty()).ifPresent(value -> {
            model.addElement(value);
            list.setSelectedIndex(model.size() - 1);
        });
    }

    private void editSelected() {
        int index = list.getSelectedIndex();
        editor.apply(Optional.of(model.get(index))).ifPresent(value -> model.set(index, value));
    }

    private void removeSelected() {
        int index = list.getSelectedIndex();
        model.remove(index);
        list.setSelectedIndex(Math.min(index, model.size() - 1));
        refresh();
    }

    private void move(int distance) {
        int index = list.getSelectedIndex();
        T value = model.remove(index);
        model.add(index + distance, value);
        list.setSelectedIndex(index + distance);
    }
}
