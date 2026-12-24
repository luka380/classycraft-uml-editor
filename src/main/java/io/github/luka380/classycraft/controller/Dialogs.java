package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.export.ImageExporter.ImageFormat;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Every question the controllers can ask the user. An empty answer means that the user cancelled.
 *
 * <p>The checks throw a {@link io.github.luka380.classycraft.repository.ValidationException} if the
 * input is not allowed. The dialog then shows the message and stays open, so nothing typed is lost.
 */
public interface Dialogs {

    /** What a new project needs. */
    record ProjectDetails(String name, String author, Path folder) {
    }

    /** What a new diagram needs; the template is {@code null} for an empty diagram. */
    record DiagramDetails(String name, Template template) {
    }

    /** The answers to "Do you want to save your changes?". */
    enum SaveChoice {
        SAVE,
        DISCARD,
        CANCEL
    }

    Optional<ProjectDetails> askForProject(ProjectDetails suggestion, Consumer<ProjectDetails> check);

    Optional<DiagramDetails> askForDiagram(String suggestedName, List<Template> templates,
                                           Consumer<DiagramDetails> check);

    Optional<String> askForText(String title, String label, String value, Consumer<String> check);

    Optional<String> askForDescription(String title, String value, Consumer<String> check);

    /** @param copy a copy of the element that the dialog may change */
    Optional<Interclass> editInterclass(String title, Interclass copy, Consumer<Interclass> check);

    /** @param boxes the elements that the ends can be moved to */
    Optional<Connection> editConnection(String title, Connection connection, List<Interclass> boxes,
                                        Consumer<Connection> check);

    Optional<ElementStyle> editStyle(ElementStyle style);

    Optional<Template> chooseTemplate(TemplateGallery gallery, Consumer<Template> delete);

    Optional<Path> chooseProjectToOpen(Path folder);

    Optional<Path> chooseProjectToSave(Path suggestion);

    Optional<Path> chooseImageToSave(Path suggestion, List<ImageFormat> formats);

    Optional<Path> chooseFolder(String title, Path folder);

    boolean confirm(String title, String question, String yes);

    SaveChoice askToSave(String projectName);

    void showAbout();
}
