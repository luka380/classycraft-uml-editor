package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.ValidationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.text.JTextComponent;

/**
 * A window with fields, "OK" and "Cancel". Template method pattern: a subclass builds its fields
 * and reads them; this class shows what is wrong and keeps the window open until all is right.
 */
abstract class FormDialog<T> extends JDialog {

    private static final int MESSAGE_WIDTH = 380;

    private final JTextArea error = new JTextArea();
    private final Consumer<T> check;
    private T result;

    FormDialog(Window owner, String title, Consumer<T> check) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.check = check;
        setName("form");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /** Reads the fields. A {@link ValidationException} tells the user what to correct. */
    protected abstract T read();

    /** Shows the window and waits until it is closed. */
    Optional<T> ask(JComponent content) {
        error.setName("error");
        error.setEditable(false);
        error.setFocusable(false);
        error.setOpaque(false);
        error.setLineWrap(true);
        error.setWrapStyleWord(true);
        error.setForeground(new Color(0xB91C1C));
        error.setBorder(BorderFactory.createEmptyBorder(0, 14, 4, 14));
        error.setVisible(false);

        JButton ok = button("OK", "ok", this::accept);
        JButton cancel = button("Cancel", "cancel", this::dispose);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(ok);
        buttons.add(cancel);
        JPanel south = new JPanel(new BorderLayout());
        south.add(error, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setMinimumSize(new Dimension(Math.max(getWidth(), MESSAGE_WIDTH), getHeight()));
        setLocationRelativeTo(getOwner());
        // Without this, the tabs of a dialog would get the keyboard first.
        findTextField(content).ifPresent(Component::requestFocusInWindow);
        setVisible(true);
        return Optional.ofNullable(result);
    }

    private static Optional<JTextComponent> findTextField(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JTextComponent text && text.isEditable()) {
                return Optional.of(text);
            }
            if (component instanceof Container inner) {
                Optional<JTextComponent> found = findTextField(inner);
                if (found.isPresent()) {
                    return found;
                }
            }
        }
        return Optional.empty();
    }

    static JButton button(String text, String name, Runnable work) {
        JButton button = new JButton(text);
        button.setName(name);
        button.addActionListener(e -> work.run());
        return button;
    }

    static <C extends Component> C named(C component, String name) {
        component.setName(name);
        return component;
    }

    private void accept() {
        try {
            T value = read();
            check.accept(value);
            result = value;
            dispose();
        } catch (ValidationException e) {
            error.setText(e.getMessage());
            error.setVisible(true);
            error.setSize(getContentPane().getWidth(), Short.MAX_VALUE);
            setSize(getWidth(), Math.max(getHeight(), getPreferredSize().height));
            validate();
        }
    }
}
