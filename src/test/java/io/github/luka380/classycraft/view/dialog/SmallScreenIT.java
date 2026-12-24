package io.github.luka380.classycraft.view.dialog;

import static io.github.luka380.classycraft.Uml.association;
import static io.github.luka380.classycraft.Uml.umlClass;
import static io.github.luka380.classycraft.Uml.umlEnum;
import static io.github.luka380.classycraft.Uml.umlInterface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.formdev.flatlaf.FlatLightLaf;
import io.github.luka380.classycraft.controller.Dialogs.ProjectDetails;
import io.github.luka380.classycraft.export.ImageExporter.ImageFormat;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.factory.UmlElementFactory;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.TemplateGallery;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Opens every window of the application on the second screen, which has only 800 x 600 points. */
class SmallScreenIT {

    private static final Duration PATIENCE = Duration.ofSeconds(15);
    private static final String LONG = "A very long explanation that goes on and on. ".repeat(60);

    @TempDir
    private static Path folder;
    private JFrame owner;
    private Rectangle screen;

    @BeforeEach
    void start() throws Exception {
        GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        assertEquals(2, devices.length, "gui-tests/run.sh starts two screens");
        screen = devices[1].getDefaultConfiguration().getBounds();
        assertEquals(new Dimension(800, 600), screen.getSize());
        owner = onEdt(() -> {
            FlatLightLaf.setup();
            JFrame frame = new JFrame(devices[1].getDefaultConfiguration());
            frame.setBounds(screen);
            frame.setVisible(true);
            return frame;
        });
    }

    @AfterEach
    void stop() throws Exception {
        onEdt(() -> {
            Arrays.stream(Window.getWindows()).forEach(Window::dispose);
            return null;
        });
    }

    private static <T> T onEdt(Callable<T> question) throws Exception {
        FutureTask<T> task = new FutureTask<>(question);
        EventQueue.invokeLater(task);
        return task.get();
    }

    private static Arguments window(String name, Consumer<SwingDialogs> question) {
        return Arguments.of(name, question);
    }

    private static <T> void refuse(T value) {
        throw new ValidationException(LONG.substring(0, 300));
    }

    static Stream<Arguments> windows() {
        String[] members = Stream.iterate(0, i -> i < 30, i -> i + 1).map(i -> "-attribute" + i + ": String")
                .toArray(String[]::new);
        Interclass order = umlClass("Order", members);
        Connection items = association(ConnectionType.COMPOSITION, order, umlClass("Item"), "items",
                Multiplicity.MANY);
        TemplateGallery gallery = new TemplateGallery(new Serializer(), folder);
        List<ImageFormat> formats = List.of(ImageFormat.values());
        Path file = folder.resolve("shop.classyp");
        return Stream.of(
                window("project", d -> d.askForProject(new ProjectDetails("Shop", "Ana", folder), p -> refuse(p))),
                window("diagram", d -> d.askForDiagram("Main", List.of(), p -> refuse(p))),
                window("one line", d -> d.askForText("Rename", "Name:", "x", t -> refuse(t))),
                window("description", d -> d.askForDescription("Description", LONG, t -> refuse(t))),
                window("class", d -> d.editInterclass("Edit class", order, c -> refuse(c))),
                window("interface", d -> d.editInterclass("Edit interface", umlInterface("I"), c -> refuse(c))),
                window("enum", d -> d.editInterclass("Edit enum", umlEnum("E", "A"), c -> refuse(c))),
                window("connection", d -> d.editConnection("Edit composition", items,
                        List.of(order, items.getTo()), c -> refuse(c))),
                window("style", d -> d.editStyle(ElementStyle.DEFAULT)),
                window("templates", d -> d.chooseTemplate(gallery, t -> { })),
                window("attribute", d -> new AttributeDialog(front(), Optional.empty()).ask()),
                window("constructor", d -> new ConstructorDialog(front(), Optional.empty()).ask()),
                window("method", d -> new MethodDialog(front(), InterclassType.CLASS, Optional.empty()).ask()),
                window("open", d -> d.chooseProjectToOpen(folder)),
                window("save", d -> d.chooseProjectToSave(file)),
                window("picture", d -> d.chooseImageToSave(file, formats)),
                window("folder", d -> d.chooseFolder("Folder for the Java code", folder)),
                window("question", d -> d.confirm("Export Java code", LONG, "Export")),
                window("unsaved changes", d -> d.askToSave(LONG)),
                window("message", d -> d.showMessage("Error", LONG, JOptionPane.ERROR_MESSAGE)),
                window("about", SwingDialogs::showAbout),
                window("colour", d -> JColorChooser.showDialog(front(), "Choose a colour", null)));
    }

    private static Window front() {
        return Arrays.stream(Window.getWindows()).filter(Window::isShowing).findFirst().orElseThrow();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("windows")
    void everyWindowFitsAndCanBeAnswered(String name, Consumer<SwingDialogs> question) throws Exception {
        Dialog dialog = open(question);
        assertUsable(dialog, name);
        List<JButton> accept = buttons(dialog).stream().filter(b -> "ok".equals(b.getName())).toList();
        if (!accept.isEmpty()) {
            // Some of these windows now show a long message and stay open.
            onEdt(() -> {
                accept.getFirst().doClick();
                return null;
            });
            if (dialog.isShowing()) {
                assertUsable(dialog, name + " with a message");
            }
        }
    }

    private Dialog open(Consumer<SwingDialogs> question) throws Exception {
        EventQueue.invokeLater(() -> question.accept(new SwingDialogs(owner, new UmlElementFactory())));
        long end = System.nanoTime() + PATIENCE.toNanos();
        while (true) {
            Optional<Dialog> open = onEdt(() -> Arrays.stream(Window.getWindows())
                    .filter(w -> w instanceof Dialog && w.isShowing()).map(Dialog.class::cast).findFirst());
            if (open.isPresent()) {
                return open.get();
            }
            assertTrue(System.nanoTime() < end, "the window did not open");
            Thread.sleep(30);
        }
    }

    private void assertUsable(Dialog dialog, String name) throws Exception {
        onEdt(() -> {
            dialog.validate();
            assertTrue(screen.contains(dialog.getBounds()), name + " is at " + dialog.getBounds());
            List<JButton> buttons = buttons(dialog).stream().filter(b -> b.getText() != null
                    && List.of("OK", "Cancel", "Open", "Save", "Choose", "Export").contains(b.getText())).toList();
            assertTrue(!buttons.isEmpty(), name + " has no button");
            for (JButton button : buttons) {
                assertTrue(isWhollyVisible(button), name + ": " + button.getText() + " is cut off");
            }
            return null;
        });
    }

    private static List<JButton> buttons(Container container) {
        return all(container).filter(c -> c instanceof JButton && c.isShowing()).map(JButton.class::cast).toList();
    }

    private static Stream<Component> all(Container container) {
        return Arrays.stream(container.getComponents())
                .flatMap(c -> Stream.concat(Stream.of(c), c instanceof Container inner ? all(inner) : Stream.empty()));
    }

    /** What does not fit must be reachable, also without a mouse. */
    @Test
    void theFieldWithTheKeyboardIsScrolledIntoView() throws Exception {
        Dialog dialog = open(d -> d.editInterclass("Edit class", umlClass("Order"), c -> { }));
        JList<?> last = (JList<?>) all(dialog).filter(c -> "method-list".equals(c.getName())).findFirst().orElseThrow();
        assertFalse(onEdt(() -> isWhollyVisible(last)), "the form is higher than the window");
        onEdt(last::requestFocusInWindow);
        long end = System.nanoTime() + PATIENCE.toNanos();
        while (!onEdt(() -> isWhollyVisible(last))) {
            assertTrue(System.nanoTime() < end, "the list stays hidden");
            Thread.sleep(30);
        }
    }

    private static boolean isWhollyVisible(JComponent component) {
        return component.getVisibleRect().getSize().equals(component.getSize());
    }
}
