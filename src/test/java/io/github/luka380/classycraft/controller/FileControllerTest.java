package io.github.luka380.classycraft.controller;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.TestApp;
import io.github.luka380.classycraft.controller.Dialogs.SaveChoice;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.storage.Snapshot;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileControllerTest {

    @TempDir
    private Path home;
    private TestApp app;
    private final Diagram diagram = diagram("Main", at(umlClass("Order"), 10, 10));
    private final Project project = project("Web shop", pack("shop", diagram));
    private Path file;

    @BeforeEach
    void start() {
        app = new TestApp(home).with(project);
        file = home.resolve("shop.classyp");
    }

    @Test
    void theFirstSaveAsksForAFileAndTheNextDoesNot() throws IOException {
        app.dialogs.answer(home.resolve("shop"));
        assertTrue(app.files.save(project));
        assertEquals(List.of("Project Web shop saved to " + file + "."), app.takeNotifications());
        app.projects.rename(diagram, "Changed");
        assertTrue(project.isChanged());
        assertTrue(app.files.save(project));
        assertFalse(project.isChanged());
        assertEquals(List.of("Save project"), app.dialogs.questions);
        assertTrue(Files.readString(file).contains("Changed"));
    }

    @Test
    void savingWithoutChangesOnlySaysSo() throws IOException {
        saveTo(project, file);
        var time = Files.getLastModifiedTime(file);
        app.takeNotifications();
        assertTrue(app.files.save(project));
        assertEquals(time, Files.getLastModifiedTime(file));
        assertEquals(List.of("Project Web shop has no changes to save."), app.takeNotifications());
    }

    @Test
    void aDeletedFileIsWrittenAgain() throws IOException {
        saveTo(project, file);
        Files.delete(file);
        app.dialogs.answer(SaveChoice.CANCEL);
        assertFalse(app.files.mayCloseAll(), "the content is nowhere else");
        assertTrue(app.files.save(project));
        assertTrue(Files.exists(file));
        assertTrue(app.files.mayCloseAll());
    }

    private void saveTo(Project target, Path path) {
        app.dialogs.answer(path);
        assertTrue(app.files.saveAs(target));
    }

    @Test
    void saveAsAsksBeforeItReplacesAFile() throws IOException {
        Files.writeString(file, "precious");
        app.dialogs.answer(file, FakeDialogs.CANCEL);
        assertFalse(app.files.saveAs(project));
        assertEquals("precious", Files.readString(file));
        app.dialogs.answer(file, true);
        assertTrue(app.files.saveAs(project));
        assertEquals(file, project.getFile().orElseThrow());
    }

    @Test
    void twoOpenProjectsCannotShareAFile() throws IOException {
        Project other = project("Other");
        app.with(other);
        saveTo(project, file);
        byte[] before = Files.readAllBytes(file);
        for (Path name : otherNamesOf(file)) {
            app.dialogs.answer(name);
            assertFalse(app.files.saveAs(other), name.toString());
            assertTrue(app.takeProblems().getFirst().contains("belongs to the open project \"Web shop\""));
        }
        Files.delete(file);
        app.dialogs.answer(home.resolve("x/../SHOP.classyp"));
        assertFalse(app.files.saveAs(other), "the deleted file still belongs to its project");
        Files.write(file, before);
        assertTrue(other.getFile().isEmpty());
    }

    /** The same file through a link, a detour, a relative path and, where it is the same, in capitals. */
    private List<Path> otherNamesOf(Path path) throws IOException {
        List<Path> names = new ArrayList<>(List.of(path, home.resolve("../" + home.getFileName() + "/shop.classyp"),
                Path.of("").toAbsolutePath().relativize(path)));
        names.add(Files.createSymbolicLink(home.resolve("link.classyp"), path));
        Path capitals = home.resolve("SHOP.classyp");
        if (Files.exists(capitals)) {
            names.add(capitals);
        }
        return names;
    }

    @Test
    void openingAnOpenFileShowsTheProjectThatIsAlreadyThere() throws IOException {
        saveTo(project, file);
        app.projects.rename(project, "Gamma");
        app.takeNotifications();
        String before = app.snapshot();
        for (Path name : otherNamesOf(file)) {
            assertSame(project, app.files.open(name).orElseThrow(), name.toString());
            assertEquals(List.of("Project Gamma is already open."), app.takeNotifications());
        }
        assertEquals(before, app.snapshot());
        assertTrue(app.commands.canUndo(), "nothing was opened, so the history stays");
        Files.writeString(file, "changed");
        assertSame(project, app.files.open(file).orElseThrow());
        assertTrue(app.takeProblems().getFirst().contains("another program has changed its file"));
    }

    @Test
    void aProjectThatUndoBringsBackDoesNotClaimAFileThatWasReplaced() throws IOException {
        Project other = project("Other");
        app.with(other);
        saveTo(project, file);
        app.projects.remove(project);
        app.dialogs.answer(file, true);
        assertTrue(app.files.saveAs(other));
        app.commands.undo();
        assertEquals(2, app.explorer.getProjects().size());
        assertTrue(project.isChanged(), "its content is in no file");
        assertTrue(project.getFile().isEmpty());
        assertFalse(other.isChanged());
        app.dialogs.answer(home.resolve("second.classyp"));
        assertTrue(app.files.save(project));
        assertTrue(Files.readString(file).contains("Other"));
    }

    @Test
    void aFileThatSomethingElseChangedIsNotReplacedWithoutAsking() throws IOException {
        saveTo(project, file);
        Files.writeString(file, "from outside");
        app.projects.rename(diagram, "Changed");
        app.dialogs.answer(FakeDialogs.CANCEL);
        assertFalse(app.files.save(project));
        assertEquals("from outside", Files.readString(file));
        assertTrue(project.isChanged());
        app.dialogs.answer(file, FakeDialogs.CANCEL);
        assertFalse(app.files.saveAs(project));
        assertTrue(app.dialogs.texts.getLast().contains("Another program has changed shop.classyp"));
        app.dialogs.answer(true);
        assertTrue(app.files.save(project));
        app.projects.rename(diagram, "Again");
        assertTrue(app.files.save(project), "the own file needs no question");
    }

    @Test
    void aFailedSaveIsReported() {
        assertTrue(file.toFile().mkdir());
        app.dialogs.answer(file, true);
        assertFalse(app.files.saveAs(project));
        assertTrue(app.takeProblems().getFirst().startsWith("The project could not be saved"));
        assertTrue(project.isChanged());
    }

    @Test
    void openingAddsAProjectAndForgetsTheHistory() {
        app.dialogs.answer(file);
        app.files.save(project);
        String saved = Snapshot.of(project);
        app.projects.remove(project);
        assertTrue(app.commands.canUndo());
        app.dialogs.answer(file);
        Project opened = app.files.open().orElseThrow();
        assertEquals(saved, Snapshot.of(opened));
        assertEquals(List.of(opened), app.explorer.getProjects());
        assertFalse(app.commands.canUndo());
        assertEquals(home, app.settings.getFolder());
    }

    @Test
    void aBadFileChangesNothing() throws IOException {
        app.projects.rename(diagram, "Changed");
        String before = app.snapshot();
        Files.writeString(file, "{\"@class\":\"java.lang.ProcessBuilder\"}");
        assertTrue(app.files.open(file).isEmpty());
        assertTrue(app.files.open(home.resolve("missing.classyp")).isEmpty());
        assertEquals(2, app.takeProblems().size());
        assertEquals(before, app.snapshot());
        assertTrue(app.commands.canUndo(), "the history must survive");
    }

    @Test
    void twoProjectsWithOneNameCannotBeOpen() throws IOException {
        saveTo(project, file);
        Path copy = Files.copy(file, home.resolve("copy.classyp"));
        app.takeNotifications();
        assertTrue(app.files.open(copy).isEmpty());
        assertTrue(app.takeProblems().getFirst().contains("already open"));
    }

    @Test
    void closingAsksAboutUnsavedChanges() {
        app.dialogs.answer(SaveChoice.CANCEL);
        assertFalse(app.files.mayCloseAll());
        app.dialogs.answer(SaveChoice.DISCARD);
        assertTrue(app.files.mayCloseAll());
        app.dialogs.answer(SaveChoice.SAVE, FakeDialogs.CANCEL);
        assertFalse(app.files.mayCloseAll(), "the user changed their mind in the file window");
        app.dialogs.answer(SaveChoice.SAVE, file);
        assertTrue(app.files.mayCloseAll());
        assertTrue(Files.exists(file));
        assertTrue(app.files.mayCloseAll(), "nothing is left to ask");
    }

    @Test
    void templatesAreSavedAndInserted() throws IOException {
        app.dialogs.answer("My template", "My template", FakeDialogs.CANCEL);
        app.files.saveAsTemplate(diagram);
        app.files.saveAsTemplate(diagram);
        assertEquals("Save as template", app.dialogs.questions.getLast(), "replacing needs a confirmation");
        app.dialogs.answer(new Template("My template", home.resolve("templates/My template.classyt")));
        assertEquals(1, app.files.loadTemplate(diagram).size());
        assertEquals(List.of("Order", "Order2"),
                diagram.getInterclasses().stream().map(i -> i.getName()).toList());
        assertTrue(diagram.getInterclasses().getLast().getPosition().x() > 60, "must not cover the old class");
        app.commands.undo();
        assertEquals(1, diagram.getElements().size());
        app.dialogs.answer(FakeDialogs.CANCEL);
        assertTrue(app.files.loadTemplate(diagram).isEmpty());
        app.dialogs.answer(new Template("Gone", home.resolve("gone.classyt")));
        assertTrue(app.files.loadTemplate(diagram).isEmpty());
        assertEquals(1, app.takeProblems().size());
    }

    /** Many systems allow 255 bytes in a file name, and such a letter needs two or three. */
    @Test
    void longNamesGiveFileNamesThatWork() throws IOException {
        app.settings.setFolder(home);
        for (String letter : List.of("Č", "店", "x", "<")) {
            String name = letter.repeat(100);
            app.dialogs.edit((Path suggestion) -> { });
            assertTrue(app.files.saveAs(project(name)), letter);
            app.dialogs.answer(name);
            app.files.saveAsTemplate(diagram);
            assertTrue(app.gallery.exists(name), letter);
        }
        assertEquals(List.of(), app.takeProblems());
    }

    @Test
    void pictures() {
        app.dialogs.answer(home.resolve("order"));
        app.files.exportImage(diagram);
        assertTrue(Files.exists(home.resolve("order.png")), "the ending is added");
        app.dialogs.answer(home.resolve("order.png"), FakeDialogs.CANCEL);
        app.files.exportImage(diagram);
        assertEquals("Replace file", app.dialogs.questions.getLast());
        app.files.exportImage(diagram("empty"));
        assertEquals(1, app.takeProblems().size());
    }

    @Test
    void javaCode() throws IOException {
        app.dialogs.answer(home);
        app.files.exportJava(project);
        assertTrue(Files.exists(home.resolve("web_shop/shop/main/Order.java")));
        app.dialogs.answer(home, FakeDialogs.CANCEL);
        app.files.exportJava(project);
        assertEquals("Export Java code", app.dialogs.questions.getLast());
        assertFalse(app.dialogs.texts.getLast().contains("Order.java"));
        Files.writeString(home.resolve("web_shop/shop/main/Order.java"), "mine");
        app.dialogs.answer(home, FakeDialogs.CANCEL);
        app.files.exportJava(project);
        assertTrue(app.dialogs.texts.getLast().contains("shop/main/Order.java"), "changed files are named");
        assertEquals(1, app.takeNotifications().size());
        diagram.addChild(umlClass("Bill", "-x: Unknown"));
        app.dialogs.answer(home, true);
        app.files.exportJava(project);
        assertTrue(app.takeProblems().getFirst().contains("Unknown"));
    }

    @Test
    void theMessageAboutAnExportCountsEveryFile() throws IOException {
        Path folder = home.resolve("web_shop");
        assertEquals("1 Java file written to " + folder + ".", messageOfExport());
        Files.writeString(folder.resolve("shop/main/Order.java"), "mine");
        diagram.removeChild(diagram.getInterclasses().getFirst());
        diagram.addChild(umlClass("Order", "-x: int"));
        assertEquals("1 Java file written to " + folder
                + ". It ends in .new, because another file is in its place.", messageOfExport());
        diagram.removeChild(diagram.getInterclasses().getFirst());
        diagram.addChild(umlClass("Order", "-y: int"));
        diagram.addChild(umlClass("Bill"));
        assertEquals("2 Java files written to " + folder
                + ". 1 of them ends in .new, because another file is in its place.", messageOfExport());
    }

    @Test
    void theQuestionNamesTheFilesThatGo() {
        diagram.addChild(umlClass("Bill"));
        messageOfExport();
        messageOfExport();
        assertFalse(app.dialogs.texts.getLast().contains("deleted"));
        diagram.removeChild(diagram.getInterclasses().getLast());
        messageOfExport();
        assertTrue(app.dialogs.texts.getLast().contains(
                "deleted, because the diagrams no longer need them:\nshop/main/Bill.java"));
    }

    private String messageOfExport() {
        app.dialogs.answer(home);
        if (Files.exists(home.resolve("web_shop"))) {
            app.dialogs.answer(true);
        }
        app.files.exportJava(project);
        assertEquals(1, app.messages.size());
        return app.takeNotifications().getFirst();
    }

    @Test
    void printing() {
        app.files.print(diagram);
        assertEquals(List.of("Main"), app.printer.jobs);
        app.printer.broken = true;
        app.files.print(diagram);
        app.printer.reason = null;
        app.files.print(diagram);
        app.printer.available = false;
        app.files.print(diagram);
        app.files.print(diagram("empty"));
        List<String> problems = app.takeProblems();
        assertTrue(problems.get(0).contains("Out of paper"));
        assertTrue(problems.get(1).contains("did not accept"));
        assertEquals("No printer is installed on this computer.", problems.get(2));
        assertEquals(4, problems.size());
    }
}
