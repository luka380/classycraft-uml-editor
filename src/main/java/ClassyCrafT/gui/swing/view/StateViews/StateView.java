package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Atribut;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Optional;

public abstract class StateView <T> extends JPanel {
    protected final T copy;
    protected final Dimension nameSize = new Dimension(200, 25);
    protected final Dimension listsSize = new Dimension(400, 200);
    protected final Dimension buttonsSize = new Dimension(200, 25);

    protected StateView(T obj) {
        if (obj == null) copy = getDefaultValue();
        else copy = getCopy(obj);
    }

    protected static <R extends StateView<T>, T> Optional<T> startShowing(R menuPanel, T content, String title) {
        if (JOptionPane.showConfirmDialog(null, menuPanel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != 0)
            return Optional.empty();
        return Optional.of(menuPanel.copy);
    }

    abstract T getDefaultValue();
    abstract T getCopy(T obj);

    protected interface CDocListener extends DocumentListener {

        @Override
        default void insertUpdate(DocumentEvent e) {
            textChanged();
        }

        @Override
        default void removeUpdate(DocumentEvent e) {
            textChanged();
        }

        @Override
        default void changedUpdate(DocumentEvent e) {
            textChanged();
        }

        void textChanged();
    }

    protected interface DoubleClickML extends MouseListener {

        @Override
        default void mouseClicked(MouseEvent e) {
            if(e.getClickCount() == 2)
                mouse2Clicked();
        }

        @Override
        default void mousePressed(MouseEvent e) {}

        @Override
        default void mouseReleased(MouseEvent e) {}

        @Override
        default void mouseEntered(MouseEvent e) {}

        @Override
        default void mouseExited(MouseEvent e) {}

        void mouse2Clicked();
    }
}
