package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.ValidationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeListener;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;

/**
 * A window with fields, "OK" and "Cancel". Template method pattern: a subclass builds its fields
 * and reads them; this class shows what is wrong and keeps the window open until all is right.
 */
abstract class FormDialog<T> extends JDialog {

    private static final int MESSAGE_WIDTH = 380;
    private static final int LEAST_HEIGHT = 200;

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

    Optional<T> ask(FormPanel form) {
        return ask(form.scrolling());
    }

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
        fitIntoScreen(Math.max(getWidth(), MESSAGE_WIDTH), getHeight());
        setMinimumSize(new Dimension(MESSAGE_WIDTH, Math.min(getHeight(), LEAST_HEIGHT)));
        setLocationRelativeTo(getOwner());
        KeyboardFocusManager focus = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        PropertyChangeListener scroller = e -> showField(e.getNewValue());
        focus.addPropertyChangeListener("focusOwner", scroller);
        // Without this, the tabs of a dialog would get the keyboard first.
        findTextField(content).ifPresent(Component::requestFocusInWindow);
        setVisible(true);
        focus.removePropertyChangeListener("focusOwner", scroller);
        return Optional.ofNullable(result);
    }

    /** Whoever moves through the fields with the keyboard must see where they are. */
    private void showField(Object focused) {
        if (focused instanceof JComponent field && SwingUtilities.isDescendingFrom(field, this)) {
            // A list or a text area has a scroll pane of its own, which must come into view as a whole.
            JComponent wanted = field.getParent() instanceof JViewport own ? (JComponent) own.getParent() : field;
            wanted.scrollRectToVisible(new Rectangle(wanted.getSize()));
        }
    }

    /** What does not fit scrolls; the buttons at the bottom always stay visible. */
    private void fitIntoScreen(int width, int height) {
        Rectangle screen = getGraphicsConfiguration().getBounds();
        Insets edges = getToolkit().getScreenInsets(getGraphicsConfiguration());
        screen = new Rectangle(screen.x + edges.left, screen.y + edges.top,
                screen.width - edges.left - edges.right, screen.height - edges.top - edges.bottom);
        // A scroll bar appears then, and it must not cover the fields.
        int bar = height > screen.height ? UIManager.getInt("ScrollBar.width") : 0;
        setSize(Math.min(width + bar, screen.width), Math.min(height, screen.height));
        if (isShowing()) {
            setLocation(Math.clamp(getX(), screen.x, screen.x + screen.width - getWidth()),
                    Math.clamp(getY(), screen.y, screen.y + screen.height - getHeight()));
        }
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
            fitIntoScreen(getWidth(), Math.max(getHeight(), getPreferredSize().height));
            validate();
        }
    }
}
