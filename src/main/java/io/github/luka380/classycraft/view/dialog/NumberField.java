package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.ValidationException;
import javax.swing.JFormattedTextField;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;

/**
 * A field for a whole number with arrows next to it. A plain spinner quietly goes back to the old
 * number when the new one is not allowed; this one keeps the text, so that the user can correct it.
 */
class NumberField extends JSpinner {

    private final int minimum;
    private final int maximum;
    private final JFormattedTextField field;

    NumberField(String name, int value, int minimum, int maximum) {
        super(new SpinnerNumberModel(value, minimum, maximum, 1));
        this.minimum = minimum;
        this.maximum = maximum;
        setName(name);
        NumberEditor editor = new NumberEditor(this, "0");
        setEditor(editor);
        field = editor.getTextField();
        field.setFocusLostBehavior(JFormattedTextField.PERSIST);
        // Enter means "OK", as in every other field.
        field.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "none");
    }

    /** The number as it stands in the field. */
    int read() {
        String text = field.getText().strip();
        if (text.matches("\\d{1,9}")) {
            int number = Integer.parseInt(text);
            if (number >= minimum && number <= maximum) {
                return number;
            }
        }
        String label = getAccessibleContext().getAccessibleName().replace(":", "");
        throw new ValidationException("\"" + label + "\" must be a whole number from " + minimum + " to " + maximum
                + ".");
    }
}
