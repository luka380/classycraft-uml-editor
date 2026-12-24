package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.export.ImageExporter.ImageFormat;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Plays the user. Answers are given in advance; a question without an answer fails the test. Like
 * the real dialogs, it asks again when the check refuses an answer.
 */
public class FakeDialogs implements Dialogs {

    /** The answer of a user who presses "Cancel". */
    public static final Object CANCEL = new Object();

    /** The questions that were asked, by their titles. */
    public final List<String> questions = new ArrayList<>();
    /** What the yes-or-no questions said. */
    public final List<String> texts = new ArrayList<>();
    /** Why answers were refused. */
    public final List<String> refusals = new ArrayList<>();
    private final Deque<Object> answers = new ArrayDeque<>();

    public FakeDialogs answer(Object... values) {
        answers.addAll(Arrays.asList(values));
        return this;
    }

    /** For questions with an object to edit: the answer is what the user does with it. */
    public <T> FakeDialogs edit(Consumer<T> change) {
        answers.add(change);
        return this;
    }

    /** Takes back the answers that were not needed. */
    public void clear() {
        answers.clear();
    }

    private Object next(String question) {
        questions.add(question);
        if (answers.isEmpty()) {
            throw new AssertionError("Unexpected question: " + question);
        }
        return answers.remove();
    }

    @SuppressWarnings("unchecked")
    private <T> Optional<T> ask(String question, T value, Consumer<T> check) {
        while (true) {
            Object answer = next(question);
            if (answer == CANCEL) {
                return Optional.empty();
            }
            T result = value;
            if (answer instanceof Consumer<?> change) {
                ((Consumer<T>) change).accept(value);
            } else {
                result = (T) answer;
            }
            try {
                check.accept(result);
                return Optional.of(result);
            } catch (ValidationException e) {
                refusals.add(e.getMessage());
            }
        }
    }

    @Override
    public Optional<ProjectDetails> askForProject(ProjectDetails suggestion, Consumer<ProjectDetails> check) {
        return ask("New project", suggestion, check);
    }

    @Override
    public Optional<DiagramDetails> askForDiagram(String suggestedName, List<Template> templates,
                                                  Consumer<DiagramDetails> check) {
        return ask("New diagram", new DiagramDetails(suggestedName, null), check);
    }

    @Override
    public Optional<String> askForText(String title, String label, String value, Consumer<String> check) {
        return ask(title, value, check);
    }

    @Override
    public Optional<String> askForDescription(String title, String value, Consumer<String> check) {
        return ask(title, value, check);
    }

    @Override
    public Optional<Interclass> editInterclass(String title, Interclass copy, Consumer<Interclass> check) {
        return ask(title, copy, check);
    }

    @Override
    public Optional<Connection> editConnection(String title, Connection connection, List<Interclass> boxes,
                                               Consumer<Connection> check) {
        return ask(title, connection, check);
    }

    @Override
    public Optional<ElementStyle> editStyle(ElementStyle style) {
        return ask("Style", style, s -> { });
    }

    @Override
    public Optional<Template> chooseTemplate(TemplateGallery gallery, Consumer<Template> delete) {
        return ask("Template", null, t -> { });
    }

    @Override
    public Optional<Path> chooseProjectToOpen(Path folder) {
        return ask("Open project", folder, p -> { });
    }

    @Override
    public Optional<Path> chooseProjectToSave(Path suggestion) {
        return ask("Save project", suggestion, p -> { });
    }

    @Override
    public Optional<Path> chooseImageToSave(Path suggestion, List<ImageFormat> formats) {
        return ask("Export picture", suggestion, p -> { });
    }

    @Override
    public Optional<Path> chooseFolder(String title, Path folder) {
        return ask(title, folder, p -> { });
    }

    @Override
    public boolean confirm(String title, String question, String yes) {
        texts.add(question);
        return ask(title, true, b -> { }).orElse(false);
    }

    @Override
    public SaveChoice askToSave(String question) {
        return ask("Unsaved changes", SaveChoice.CANCEL, c -> { }).orElse(SaveChoice.CANCEL);
    }

    @Override
    public void showAbout() {
        questions.add("About");
    }
}
