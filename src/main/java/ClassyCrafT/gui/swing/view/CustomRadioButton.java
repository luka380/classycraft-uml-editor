package ClassyCrafT.gui.swing.view;

import lombok.Getter;
import lombok.Setter;

import javax.swing.*;

@Setter
@Getter
public class CustomRadioButton<T> extends JRadioButton {
    private T carry;

    public CustomRadioButton(String text) {
        super(text);
    }

}
