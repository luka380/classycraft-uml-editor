package io.github.luka380.classycraft.view;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.storage.Serializer;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The tree, the files and the end of the application, used with the real mouse and keyboard. */
class ProjectIT {

    @TempDir
    private Path home;
    private Path file;
    private User user;
    private Project project;

    @BeforeEach
    void start() throws Exception {
        file = home.resolve("shop.classyp");
        new Serializer().saveProject(project("Shop",
                pack("orders", diagram("Main", at(umlClass("Order"), 100, 80)), diagram("Second")),
                pack("people")), file);
        user = new User(home.resolve("settings"), Optional.of(file));
        user.waitFor("the project", () -> !user.explorer().getProjects().isEmpty());
        user.get("canvas");
        project = user.explorer().getProjects().getFirst();
    }

    @AfterEach
    void stop() {
        user.close();
    }

    private void waitForStatus(String part) {
        user.waitFor("the status \"" + part + "\"", () -> label("status-message").contains(part));
    }

    private String label(String name) {
        return ((JLabel) user.get(name)).getText();
    }

    private String messageInFront() {
        return ((JTextArea) user.get("message")).getText();
    }

    private void change() {
        user.clickTree("Second");
        user.key(KeyEvent.VK_DELETE);
        user.waitFor("the change", project::isChanged);
    }

    @Test
    void theTreeControlsWhatIsOpen() {
        JTabbedPane tabs = (JTabbedPane) user.get("diagram-tabs");
        assertEquals(2, tabs.getTabCount());
        assertEquals("orders", label("open-title"));
        user.doubleClickTree("Second");
        assertEquals(1, tabs.getSelectedIndex());
        user.doubleClickTree("people");
        assertEquals("people", label("open-title"));
        assertEquals("This package has no diagrams yet.", label("empty-hint"));
        user.click("hint-ADD_DIAGRAM");
        user.type("Persons");
        user.ok();
        assertEquals("Persons", tabs.getTitleAt(0));
        user.doubleClickTree("Shop *");
        assertEquals("Shop", label("open-title"));
        user.menu("Edit", "UNDO");
        assertEquals("people", label("open-title"), "undo shows what it changed");
        assertEquals(0, tabs.getTabCount());
    }

    @Test
    void theToolbarChangesTheTree() {
        user.clickTree("Shop");
        user.click("button-EDIT_AUTHOR");
        user.fill("text", "Marija");
        user.ok();
        assertTrue(label("open-subtitle").contains("Author: Marija"), "the right side observes the project");
        user.clickTree("orders");
        user.click("button-RENAME");
        user.fill("text", "sales");
        user.ok();
        assertEquals("sales", label("open-title"));
        user.click("button-REMOVE");
        user.waitFor("the package to go", () -> project.getChildren().size() == 1);
        user.click("button-UNDO");
        user.waitFor("the package to return", () -> project.getChildren().size() == 2);
    }

    @Test
    void renamingInTheTree() {
        user.clickTree("Second");
        user.key(KeyEvent.VK_F2);
        user.ctrl(KeyEvent.VK_A);
        user.type("Details");
        user.key(KeyEvent.VK_ENTER);
        user.waitFor("the new name", () -> names().equals(List.of("Main", "Details")));
        JTabbedPane tabs = (JTabbedPane) user.get("diagram-tabs");
        assertEquals("Details", tabs.getTitleAt(1), "the tab observes the model");
        user.key(KeyEvent.VK_F2);
        user.ctrl(KeyEvent.VK_A);
        user.type("Main");
        user.key(KeyEvent.VK_ENTER);
        assertTrue(messageInFront().contains("Main"), "a name that is taken is explained");
        user.close(user.button("OK"));
        assertEquals(List.of("Main", "Details"), names());
        user.ctrl(KeyEvent.VK_Z);
        assertEquals("Second", tabs.getTitleAt(1));
    }

    private List<String> names() {
        return ((PackageNode) project.getChildren().getFirst()).getDiagrams().stream().map(Diagram::getName).toList();
    }

    @Test
    void theContextMenuOfTheTree() {
        user.moveToTree("orders");
        user.rightClick();
        user.click("item-ADD_PACKAGE");
        user.type("inner");
        user.ok();
        assertEquals("inner", ((PackageNode) project.getChildren().getFirst()).getChildren().getLast().getName());
        user.moveToTree("orders");
        user.rightClick();
        user.click("item-REMOVE");
        user.waitFor("the package to go", () -> project.getChildren().size() == 1);
        assertEquals("Welcome", label("open-title"), "the open package is gone");
    }

    @Test
    void savingUnderANewName() throws Exception {
        change();
        assertTrue(user.frame().getTitle().contains("Shop *"));
        user.ctrl(KeyEvent.VK_S);
        user.waitFor("saving", () -> !project.isChanged());
        assertEquals("Shop - ClassyCraft", user.frame().getTitle());
        user.menu("File", "SAVE_AS");
        typePath(home.resolve("copy"));
        user.waitFor("the copy", () -> Files.exists(home.resolve("copy.classyp")));
        assertEquals(1, new Serializer().openProject(home.resolve("copy.classyp")).stream()
                .filter(Diagram.class::isInstance).count());
    }

    /** The file chooser of Swing starts in its name field. */
    private void typePath(Path path) {
        user.waitFor("the file window", () -> user.dialog().isPresent());
        user.ctrl(KeyEvent.VK_A);
        user.type(path.toString());
        user.key(KeyEvent.VK_ENTER);
    }

    @Test
    void openingAFile() throws Exception {
        Files.writeString(home.resolve("bad.classyp"), "{\"kind\":\"java.lang.Runtime\"");
        new Serializer().saveProject(project("Other", pack("p", diagram("d"))), home.resolve("other.classyp"));
        user.ctrl(KeyEvent.VK_O);
        typePath(home.resolve("bad.classyp"));
        assertTrue(messageInFront().contains("bad.classyp could not be opened"));
        user.close(user.button("OK"));
        assertEquals(List.of(project), user.explorer().getProjects());
        user.ctrl(KeyEvent.VK_O);
        typePath(home.resolve("other.classyp"));
        user.waitFor("the second project", () -> user.explorer().getProjects().size() == 2);
        assertEquals("p", label("open-title"));
    }

    @Test
    void theTreeFollowsTheDiagramInFront() throws Exception {
        Path otherFile = home.resolve("other.classyp");
        new Serializer().saveProject(project("Other", pack("p", diagram("d"))), otherFile);
        user.ctrl(KeyEvent.VK_O);
        typePath(otherFile);
        user.waitFor("the second project", () -> user.explorer().getProjects().size() == 2);
        user.doubleClickTree("orders");
        assertEquals("orders", selectedInTree());
        user.click(user.get("diagram-tabs"), new Point(100, 15));
        user.waitFor("the second tab", () -> selectedInTree().equals("Second"));
        user.doubleClickTree("Main");
        user.clickTree("Other");
        assertEquals("Other - ClassyCraft", user.frame().getTitle());
        user.moveTo(140, 100);
        user.press();
        user.moveTo(240, 200);
        user.release();
        assertEquals("Main", selectedInTree());
        user.ctrl(KeyEvent.VK_S);
        waitForStatus("Project Shop saved");
        assertFalse(project.isChanged());
        user.clickTree("Other");
        user.ctrl(KeyEvent.VK_S);
        waitForStatus("Project Other has no changes to save.");
    }

    private String selectedInTree() {
        JTree tree = (JTree) user.get("tree");
        return User.onEdt(() -> tree.getLastSelectedPathComponent().toString());
    }

    @Test
    void picturesAndCode() throws Exception {
        user.ctrl(KeyEvent.VK_E);
        typePath(home.resolve("order.png"));
        waitForStatus("Picture saved");
        assertTrue(ImageIO.read(home.resolve("order.png").toFile()).getWidth() > 50);
        user.ctrl(KeyEvent.VK_J);
        user.waitFor("the folder window", () -> user.dialog().isPresent());
        user.close(user.button("Choose"));
        waitForStatus("Java files written");
        assertTrue(Files.exists(home.resolve("shop/orders/main/Order.java")));
    }

    @Test
    void templates() {
        Diagram main = ((PackageNode) project.getChildren().getFirst()).getDiagrams().getFirst();
        user.menu("Diagram", "SAVE_TEMPLATE");
        user.ctrl(KeyEvent.VK_A);
        user.type("Mine");
        user.ok();
        waitForStatus("Template Mine saved");
        user.ctrl(KeyEvent.VK_T);
        user.ok();
        user.waitFor("the template", () -> main.getInterclasses().size() == 2);
        user.ctrl(KeyEvent.VK_T);
        user.click("delete-template");
        user.close(user.button("Delete"));
        user.close(user.get("cancel"));
        assertFalse(user.framework.getTemplateGallery().exists("Mine"));
    }

    @Test
    void longNamesDoNotPushTheRestAway() {
        user.doubleClickTree("people");
        user.menu("Project", "RENAME");
        user.fill("text", "p".repeat(100));
        user.ok();
        user.menu("Project", "EDIT_AUTHOR");
        user.fill("text", "a".repeat(100));
        user.ok();
        for (String name : List.of("open-title", "open-subtitle")) {
            Component label = user.get(name);
            assertTrue(User.onEdt(() -> SwingUtilities.getRootPane(label).contains(SwingUtilities.convertPoint(label,
                    label.getWidth() - 1, label.getHeight() - 1, SwingUtilities.getRootPane(label)))), name);
        }
        assertTrue(label("open-subtitle").startsWith("Project: Shop"));
    }

    @Test
    void aDamagedTemplateDoesNotBlockTheGallery() throws Exception {
        Path templates = Files.createDirectories(home.resolve("settings/templates"));
        user.framework.getTemplateGallery().save("Good", diagram("d", umlClass("Added", "-x: int")));
        Files.writeString(templates.resolve("Bad.classyt"), Files.readString(templates.resolve("Good.classyt"))
                .replaceFirst("\"attributes\" : \\[", "$0 null, "));
        user.ctrl(KeyEvent.VK_T);
        assertTrue(((JTextArea) user.get("template-problem")).getText().contains("an attribute is missing"));
        user.key(KeyEvent.VK_DOWN);
        user.waitFor("the preview", () -> !user.isVisible("template-problem"));
        user.ok();
        waitForStatus("Template Good added");
    }

    @Test
    void withoutAPrinterThereIsAnExplanation() {
        user.ctrl(KeyEvent.VK_P);
        assertTrue(messageInFront().contains("printer"));
        user.close(user.button("OK"));
    }

    @Test
    void theAboutWindow() {
        user.menu("Help", "ABOUT");
        assertTrue(messageInFront().contains("Marija"));
        user.close(user.button("OK"));
    }

    @Test
    void closingTheWindowProtectsUnsavedChanges() throws Exception {
        change();
        closeWindow();
        user.close(user.button("Cancel"));
        assertFalse(user.isClosed());
        user.ctrl(KeyEvent.VK_Q);
        user.click(user.button("Save"));
        user.waitFor("the end", user::isClosed);
        assertEquals(1, new Serializer().openProject(file).stream().filter(Diagram.class::isInstance).count());
        assertTrue(Files.readString(home.resolve("settings/log.txt")).contains("ClassyCraft closed."));
    }

    @Test
    void closingWithoutSaving() throws Exception {
        change();
        closeWindow();
        user.click(user.button("Don't save"));
        user.waitFor("the end", user::isClosed);
        assertEquals(2, new Serializer().openProject(file).stream().filter(Diagram.class::isInstance).count());
    }

    private void closeWindow() {
        EventQueue.invokeLater(() ->
                user.frame().dispatchEvent(new WindowEvent(user.frame(), WindowEvent.WINDOW_CLOSING)));
    }
}
