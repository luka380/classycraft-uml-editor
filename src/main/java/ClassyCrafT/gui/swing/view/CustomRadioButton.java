package ClassyCrafT.gui.swing.view;

import javax.swing.*;

public class CustomRadioButton<T> extends JRadioButton {

    public T carry;

    public CustomRadioButton() {
    }

    public CustomRadioButton(String text) {
        super(text);
    }
}
