package io.github.luka380.classycraft.view.dialog;

import java.awt.Window;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;

/** Asks for one text, on one line or on several. */
class TextDialog extends FormDialog<String> {

    private final JTextComponent field;

    private TextDialog(Window owner, String title, JTextComponent field, Consumer<String> check) {
        super(owner, title, check);
        this.field = named(field, "text");
    }

    static Optional<String> askLine(Window owner, String title, String label, String value, Consumer<String> check) {
        JTextField field = new JTextField(value, 24);
        field.selectAll();
        return new TextDialog(owner, title, field, check).ask(new FormPanel().addRow(label, field).fill());
    }

    static Optional<String> askLines(Window owner, String title, String value, Consumer<String> check) {
        JTextArea area = new JTextArea(value, 8, 40);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return new TextDialog(owner, title, area, check).ask(new FormPanel().addWide(new JScrollPane(area), 1));
    }

    @Override
    protected String read() {
        return field.getText();
    }
}
