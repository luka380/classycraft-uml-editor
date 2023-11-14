package ClassyCrafT.gui.swing.view.CustomComponents;

import javax.swing.*;

public class CustomRadioButton<T> extends JRadioButton {
    private T carry;

    public CustomRadioButton(String text) {
        super(text);
    }

    public T getCarry() {
        return carry;
    }

    public void setCarry(T carry) {
        this.carry = carry;
    }
}
