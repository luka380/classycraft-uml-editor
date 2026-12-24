package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.controller.Dialogs.SaveChoice;
import io.github.luka380.classycraft.export.CodeProblemsException;
import io.github.luka380.classycraft.export.DiagramPage;
import io.github.luka380.classycraft.export.ImageExporter;
import io.github.luka380.classycraft.export.ImageExporter.ImageFormat;
import io.github.luka380.classycraft.export.JavaExporter;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.Settings;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/** Everything that reads or writes files: projects, templates, pictures, code and paper. */
public class FileController extends Controller {

    private static final int TEMPLATE_GAP = 60;

    private final ProjectExplorer explorer;
    private final Dialogs dialogs;
    private final Printer printer;
    private final Settings settings;
    private final Serializer serializer;
    private final TemplateGallery gallery;
    private final DiagramController diagramController;

    public FileController(CommandManager commandManager, MessageGenerator messages, ProjectExplorer explorer,
                          Dialogs dialogs, Printer printer, Settings settings, Serializer serializer,
                          TemplateGallery gallery, DiagramController diagramController) {
        super(commandManager, messages);
        this.explorer = explorer;
        this.dialogs = dialogs;
        this.printer = printer;
        this.settings = settings;
        this.serializer = serializer;
        this.gallery = gallery;
        this.diagramController = diagramController;
    }

    // ---- projects ----

    public Optional<Project> open() {
        return dialogs.chooseProjectToOpen(settings.getFolder()).flatMap(this::open);
    }

    /** The file is read completely before anything changes, so a bad file cannot harm the open projects. */
    public Optional<Project> open(Path file) {
        try {
            Project project = serializer.openProject(file);
            if (!explorer.isNameFree(project.getName(), null)) {
                report(SystemEvent.PROJECT_ALREADY_OPEN, project.getName());
                return Optional.empty();
            }
            explorer.addChild(project);
            // Opening cannot be undone, so the history starts again.
            getCommandManager().clear();
            rememberFolder(file);
            report(SystemEvent.PROJECT_OPENED, project.getName());
            return Optional.of(project);
        } catch (IOException e) {
            report(SystemEvent.FILE_NOT_OPENED, file.getFileName(), describe(e));
            return Optional.empty();
        }
    }

    /** @return whether the project is saved now */
    public boolean save(Project project) {
        if (!project.isChanged()) {
            return true;
        }
        return project.getFile().map(file -> write(project, file)).orElseGet(() -> saveAs(project));
    }

    public boolean saveAs(Project project) {
        Path folder = project.getFolder().orElseGet(settings::getFolder);
        Path suggestion = project.getFile().orElseGet(
                () -> folder.resolve(toFileName(project.getName()) + "." + Serializer.PROJECT_EXTENSION));
        Optional<Path> chosen = dialogs.chooseProjectToSave(suggestion)
                .map(f -> withExtension(f, List.of(Serializer.PROJECT_EXTENSION)));
        if (chosen.isEmpty() || !mayWrite(chosen.get())) {
            return false;
        }
        Path file = chosen.get();
        boolean usedByOther = explorer.getProjects().stream().filter(p -> p != project)
                .anyMatch(p -> p.getFile().filter(f -> isSameFile(f, file)).isPresent());
        if (usedByOther) {
            report(SystemEvent.PROJECT_NOT_SAVED, "Another open project is saved in " + file + ".");
            return false;
        }
        return write(project, file);
    }

    private boolean write(Project project, Path file) {
        try {
            serializer.saveProject(project, file);
            rememberFolder(file);
            report(SystemEvent.PROJECT_SAVED, project.getName(), file);
            return true;
        } catch (IOException e) {
            report(SystemEvent.PROJECT_NOT_SAVED, describe(e));
            return false;
        }
    }

    /** @return false if the user wants to go back, or if saving failed */
    public boolean mayClose(Project project) {
        if (!project.isChanged()) {
            return true;
        }
        SaveChoice choice = dialogs.askToSave(project.getName());
        return choice == SaveChoice.DISCARD || choice == SaveChoice.SAVE && save(project);
    }

    public boolean mayCloseAll() {
        return explorer.getProjects().stream().allMatch(this::mayClose);
    }

    // ---- templates ----

    public void saveAsTemplate(Diagram diagram) {
        dialogs.askForText("Save as template", "Name of the template:", diagram.getName(), Names::requireName)
                .filter(name -> !gallery.exists(name) || dialogs.confirm("Save as template",
                        "There is already a template named \"" + name + "\". Replace it?", "Replace"))
                .ifPresent(name -> {
                    try {
                        gallery.save(name, diagram);
                        report(SystemEvent.TEMPLATE_SAVED, name);
                    } catch (IOException e) {
                        report(SystemEvent.TEMPLATE_FAILED, describe(e));
                    }
                });
    }

    /** Lets the user choose a template and adds a copy of its elements to the diagram. */
    public List<DiagramElement> loadTemplate(Diagram diagram) {
        Optional<Template> template = dialogs.chooseTemplate(gallery, this::deleteTemplate);
        if (template.isEmpty()) {
            return List.of();
        }
        try {
            Diagram content = gallery.load(template.get());
            int freeX = diagram.getElements().isEmpty() ? 0
                    : (int) new DiagramScene(diagram).getBounds().getMaxX() + TEMPLATE_GAP;
            List<DiagramElement> added = diagramController.addTemplate(diagram, content, freeX);
            if (!added.isEmpty()) {
                report(SystemEvent.TEMPLATE_LOADED, template.get().name());
            }
            return added;
        } catch (IOException e) {
            report(SystemEvent.TEMPLATE_FAILED, describe(e));
            return List.of();
        }
    }

    private void deleteTemplate(Template template) {
        if (!dialogs.confirm("Delete template",
                "Delete the template \"" + template.name() + "\" for good?", "Delete")) {
            return;
        }
        try {
            gallery.delete(template);
            report(SystemEvent.TEMPLATE_DELETED, template.name());
        } catch (IOException e) {
            report(SystemEvent.TEMPLATE_FAILED, describe(e));
        }
    }

    // ---- export ----

    public void exportImage(Diagram diagram) {
        if (isEmpty(diagram)) {
            return;
        }
        Path suggestion = folderOf(diagram.getProject()).resolve(toFileName(diagram.getName()) + ".png");
        List<ImageFormat> formats = List.of(ImageFormat.values());
        dialogs.chooseImageToSave(suggestion, formats)
                .map(f -> withExtension(f, formats.stream().flatMap(i -> i.getExtensions().stream()).toList()))
                .filter(this::mayWrite).ifPresent(file -> {
                    try {
                        new ImageExporter().export(diagram, file);
                        report(SystemEvent.IMAGE_EXPORTED, file);
                    } catch (IOException e) {
                        report(SystemEvent.IMAGE_NOT_EXPORTED, describe(e));
                    }
                });
    }

    public void exportJava(Project project) {
        Optional<Path> target = dialogs.chooseFolder("Folder for the Java code", folderOf(Optional.of(project)));
        if (target.isEmpty()) {
            return;
        }
        Path folder = JavaExporter.folderFor(project, target.get());
        try {
            if (isFilled(folder) && !dialogs.confirm("Export Java code", folder + " already exists.\n"
                    + "Files from an earlier export will be replaced. Other files stay as they are.", "Export")) {
                return;
            }
            int count = new JavaExporter().export(project, target.get());
            report(SystemEvent.CODE_EXPORTED, count, folder);
        } catch (CodeProblemsException e) {
            report(SystemEvent.DIAGRAM_HAS_PROBLEMS, e.getMessage());
        } catch (IOException e) {
            report(SystemEvent.CODE_NOT_EXPORTED, describe(e));
        }
    }

    public void print(Diagram diagram) {
        if (isEmpty(diagram)) {
            return;
        }
        if (!printer.isAvailable()) {
            report(SystemEvent.NO_PRINTER);
            return;
        }
        try {
            if (printer.print(diagram.getName(), new DiagramPage(diagram))) {
                report(SystemEvent.DIAGRAM_PRINTED, diagram.getName());
            }
        } catch (PrinterException e) {
            // Java often gives no reason, for example when the print command of the system is missing.
            report(SystemEvent.PRINTING_FAILED,
                    e.getMessage() == null ? "The printer did not accept the job." : e.getMessage());
        }
    }

    // ---- helpers ----

    private boolean isEmpty(Diagram diagram) {
        if (diagram.getElements().isEmpty()) {
            report(SystemEvent.DIAGRAM_IS_EMPTY);
            return true;
        }
        return false;
    }

    private Path folderOf(Optional<Project> project) {
        return project.flatMap(Project::getFolder).orElseGet(settings::getFolder);
    }

    private boolean mayWrite(Path file) {
        return !Files.exists(file) || dialogs.confirm("Replace file",
                file.getFileName() + " already exists. Replace it?", "Replace");
    }

    private void rememberFolder(Path file) {
        try {
            settings.setFolder(file.toAbsolutePath().getParent());
        } catch (IOException e) {
            report(SystemEvent.SETTINGS_FAILED, describe(e));
        }
    }

    private static boolean isFilled(Path folder) throws IOException {
        if (!Files.isDirectory(folder)) {
            return false;
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.findAny().isPresent();
        }
    }

    private static boolean isSameFile(Path a, Path b) {
        try {
            return a.equals(b) || Files.exists(b) && Files.isSameFile(a, b);
        } catch (IOException e) {
            return false;
        }
    }

    /** Adds the first extension if the name has none of them. */
    private static Path withExtension(Path file, List<String> extensions) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        return extensions.stream().anyMatch(e -> name.endsWith("." + e)) ? file
                : file.resolveSibling(file.getFileName() + "." + extensions.getFirst());
    }

    private static String toFileName(String name) {
        return name.replaceAll("[^\\p{L}\\p{N} _-]", "_");
    }

    /** Java often reports only the file name; this adds what is wrong with it. */
    private static String describe(IOException e) {
        if (e instanceof AccessDeniedException) {
            return "Access to " + e.getMessage() + " was denied.";
        }
        if (e.getClass() == FileSystemException.class || e.getMessage() == null) {
            return e.toString().replaceFirst("^[\\w.]+Exception: ", "");
        }
        return e.getMessage();
    }
}
