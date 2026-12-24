package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.core.ApplicationFramework;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import java.awt.AWTException;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Robot;
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTree;
import javax.swing.SwingUtilities;

/**
 * Sits in front of the real window and uses the real mouse and keyboard. Everything waits until
 * the window has reacted, so the tests need no fixed pauses.
 */
final class User implements AutoCloseable {

    private static final Duration PATIENCE = Duration.ofSeconds(15);
    /** Keys on an American keyboard that need Shift. */
    private static final Map<Character, Integer> SHIFTED = Map.of('<', KeyEvent.VK_COMMA, '>', KeyEvent.VK_PERIOD,
            '_', KeyEvent.VK_MINUS, ':', KeyEvent.VK_SEMICOLON, '?', KeyEvent.VK_SLASH);

    private final Robot robot;
    final ApplicationFramework framework;

    User(Path home, Optional<Path> project) throws AWTException {
        robot = new Robot();
        robot.setAutoDelay(12);
        framework = new ApplicationFramework(home);
        new SwingGui(framework).start(project);
        waitFor("the main window", () -> find("main").isPresent());
        waitFor("the focus", () -> frame().isFocused());
    }

    ProjectExplorer explorer() {
        return framework.getRepository().getProjectExplorer();
    }

    // ---- looking ----

    static <T> T onEdt(Callable<T> question) {
        AtomicReference<T> answer = new AtomicReference<>();
        AtomicReference<Exception> problem = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    answer.set(question.call());
                } catch (Exception e) {
                    problem.set(e);
                }
            });
        } catch (InterruptedException | InvocationTargetException e) {
            throw new AssertionError(e);
        }
        if (problem.get() != null) {
            throw new AssertionError(problem.get());
        }
        return answer.get();
    }

    void waitFor(String what, BooleanSupplier condition) {
        long end = System.nanoTime() + PATIENCE.toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() > end) {
                throw new AssertionError("Waited in vain for " + what);
            }
            robot.delay(30);
        }
        robot.waitForIdle();
    }

    MainFrame frame() {
        return (MainFrame) Arrays.stream(Window.getWindows()).filter(w -> w instanceof MainFrame && w.isShowing())
                .findFirst().orElseThrow();
    }

    private static boolean hasFocus() {
        return onEdt(() -> KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow() != null);
    }

    boolean isClosed() {
        return Arrays.stream(Window.getWindows()).noneMatch(w -> w instanceof JFrame && w.isShowing());
    }

    /** The dialog in front, if there is one. */
    Optional<Dialog> dialog() {
        return onEdt(() -> Arrays.stream(Window.getWindows())
                .filter(w -> w instanceof Dialog && w.isShowing()).map(Dialog.class::cast)
                .reduce((first, last) -> last));
    }

    private static Stream<Component> all(Container container) {
        return Arrays.stream(container.getComponents())
                .flatMap(c -> Stream.concat(Stream.of(c), c instanceof Container inner ? all(inner) : Stream.empty()));
    }

    /** Looks into the window in front: open menus first, then dialogs, then the main window. */
    private Optional<Component> find(String name) {
        return onEdt(() -> {
            Window front = Arrays.stream(Window.getWindows()).filter(Window::isShowing)
                    .filter(w -> w instanceof Dialog || w instanceof JFrame)
                    .reduce((first, last) -> last instanceof Dialog || !(first instanceof Dialog) ? last : first)
                    .orElse(null);
            if (front == null) {
                return Optional.empty();
            }
            Stream<Component> inPopups = Arrays.stream(Window.getWindows()).filter(Window::isShowing)
                    .filter(w -> !(w instanceof Dialog) && !(w instanceof JFrame)).flatMap(User::all);
            return Stream.of(Stream.of((Component) front), inPopups, all(front)).flatMap(s -> s)
                    .filter(c -> name.equals(c.getName()) && c.isShowing()).findFirst();
        });
    }

    Component get(String name) {
        waitFor("\"" + name + "\"", () -> find(name).isPresent());
        return find(name).orElseThrow();
    }

    boolean isVisible(String name) {
        return find(name).isPresent();
    }

    /** A button in a dialog without names, such as a file chooser. */
    Component button(String text) {
        waitFor("the button " + text, () -> findButton(text).isPresent());
        return findButton(text).orElseThrow();
    }

    private Optional<Component> findButton(String text) {
        return dialog().flatMap(d -> onEdt(() -> all(d).filter(c -> c instanceof JButton b
                && text.equals(b.getText()) && b.isShowing()).findFirst()));
    }

    // ---- mouse ----

    void moveTo(Component component, Point point) {
        Point screen = onEdt(() -> {
            Point corner = component.getLocationOnScreen();
            return new Point(corner.x + point.x, corner.y + point.y);
        });
        robot.mouseMove(screen.x, screen.y);
        robot.waitForIdle();
    }

    private static Point middle(Component component) {
        return new Point(component.getWidth() / 2, component.getHeight() / 2);
    }

    void press() {
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.waitForIdle();
    }

    void release() {
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        robot.waitForIdle();
    }

    void click() {
        press();
        release();
    }

    void rightClick() {
        robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
        robot.waitForIdle();
    }

    void wheel(int notches) {
        robot.mouseWheel(notches);
        robot.waitForIdle();
    }

    void click(Component component) {
        waitFor(component.getName() + " to be enabled", () -> onEdt(component::isEnabled));
        moveTo(component, middle(component));
        click();
    }

    void click(Component component, Point point) {
        moveTo(component, point);
        click();
    }

    void click(String name) {
        click(get(name));
    }

    /** Presses a button that closes the dialog, and waits until it is gone and its owner has the keyboard. */
    void close(Component button) {
        Dialog open = dialog().orElseThrow();
        click(button);
        waitFor("the dialog \"" + open.getTitle() + "\" to close", () -> !open.isShowing());
        waitFor("the focus after the dialog \"" + open.getTitle() + "\"", () -> isClosed() || hasFocus());
    }

    void ok() {
        close(get("ok"));
    }

    void menu(String menu, String item) {
        click("menu-" + menu);
        click("item-" + item);
    }

    // ---- keyboard ----

    void key(int code, int... modifiers) {
        for (int modifier : modifiers) {
            robot.keyPress(modifier);
        }
        robot.keyPress(code);
        robot.keyRelease(code);
        for (int modifier : modifiers) {
            robot.keyRelease(modifier);
        }
        robot.waitForIdle();
    }

    void ctrl(int code) {
        key(code, KeyEvent.VK_CONTROL);
    }

    void holding(int modifier, Runnable action) {
        robot.keyPress(modifier);
        action.run();
        robot.keyRelease(modifier);
        robot.waitForIdle();
    }

    void type(String text) {
        for (char c : text.toCharArray()) {
            if (SHIFTED.containsKey(c)) {
                key(SHIFTED.get(c), KeyEvent.VK_SHIFT);
            } else if (Character.isUpperCase(c)) {
                key(KeyEvent.getExtendedKeyCodeForChar(c), KeyEvent.VK_SHIFT);
            } else {
                key(KeyEvent.getExtendedKeyCodeForChar(c));
            }
        }
    }

    /** Replaces the text of a field. */
    void fill(String name, String text) {
        click(name);
        ctrl(KeyEvent.VK_A);
        type(text);
    }

    // ---- the diagram ----

    DiagramView view() {
        return (DiagramView) SwingUtilities.getAncestorOfClass(DiagramView.class, get("canvas"));
    }

    void moveTo(DiagramElement element) {
        DiagramView view = view();
        moveTo(view.getCanvas(), onEdt(() -> view.locate(element)));
    }

    void moveTo(int x, int y) {
        DiagramView view = view();
        moveTo(view.getCanvas(), new Point(x, y));
    }

    void click(DiagramElement element) {
        moveTo(element);
        click();
    }

    void drag(DiagramElement from, DiagramElement to) {
        moveTo(from);
        press();
        moveTo(to);
        release();
    }

    void drag(DiagramElement element, int dx, int dy) {
        DiagramView view = view();
        Point start = onEdt(() -> view.locate(element));
        drag(start.x, start.y, start.x + dx, start.y + dy);
    }

    void drag(int fromX, int fromY, int toX, int toY) {
        moveTo(fromX, fromY);
        press();
        moveTo((fromX + toX) / 2, (fromY + toY) / 2);
        moveTo(toX, toY);
        release();
    }

    // ---- the tree ----

    void moveToTree(String text) {
        JTree tree = (JTree) get("tree");
        waitFor("\"" + text + "\" in the tree", () -> onEdt(() -> row(tree, text)) >= 0);
        moveTo(tree, onEdt(() -> {
            var area = tree.getRowBounds(row(tree, text));
            return new Point(area.x + area.width / 2, area.y + area.height / 2);
        }));
    }

    private static int row(JTree tree, String text) {
        for (int i = 0; i < tree.getRowCount(); i++) {
            if (Objects.equals(tree.getPathForRow(i).getLastPathComponent().toString(), text)) {
                return i;
            }
        }
        return -1;
    }

    void clickTree(String text) {
        moveToTree(text);
        click();
    }

    void doubleClickTree(String text) {
        moveToTree(text);
        click();
        click();
    }

    @Override
    public void close() {
        onEdt(() -> {
            Arrays.stream(Window.getWindows()).forEach(Window::dispose);
            return null;
        });
        robot.waitForIdle();
    }
}
