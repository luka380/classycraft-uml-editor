package io.github.luka380.classycraft.controller;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void savingWithoutChangesDoesNothing() throws IOException {
        app.dialogs.answer(file);
        app.files.save(project);
        Files.delete(file);
        assertTrue(app.files.save(project));
        assertFalse(Files.exists(file));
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
    void twoOpenProjectsCannotShareAFile() {
        Project other = project("Other");
        app.with(other);
        app.dialogs.answer(file, file, true);
        assertTrue(app.files.saveAs(project));
        assertFalse(app.files.saveAs(other));
        assertEquals(1, app.takeProblems().size());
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
    void theSameProjectCannotBeOpenedTwice() {
        app.dialogs.answer(file);
        app.files.save(project);
        app.takeNotifications();
        assertTrue(app.files.open(file).isEmpty());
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
    void javaCode() {
        app.dialogs.answer(home);
        app.files.exportJava(project);
        assertTrue(Files.exists(home.resolve("web_shop/shop/main/Order.java")));
        app.dialogs.answer(home, FakeDialogs.CANCEL);
        app.files.exportJava(project);
        assertEquals("Export Java code", app.dialogs.questions.getLast());
        assertEquals(1, app.takeNotifications().size());
        diagram.addChild(umlClass("Bill", "-x: Unknown"));
        app.dialogs.answer(home, true);
        app.files.exportJava(project);
        assertTrue(app.takeProblems().getFirst().contains("Unknown"));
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
