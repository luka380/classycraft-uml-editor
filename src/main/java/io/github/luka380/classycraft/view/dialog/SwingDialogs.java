package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.controller.Dialogs;
import io.github.luka380.classycraft.export.ImageExporter.ImageFormat;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.factory.ElementFactory;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import io.github.luka380.classycraft.view.Icons;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Asks the user with Swing windows. */
public class SwingDialogs implements Dialogs {

    private static final int MESSAGE_COLUMNS = 48;
    private static final int MAX_MESSAGE_ROWS = 16;

    private final Window owner;
    private final ElementFactory factory;

    public SwingDialogs(Window owner, ElementFactory factory) {
        this.owner = owner;
        this.factory = factory;
    }

    @Override
    public Optional<ProjectDetails> askForProject(ProjectDetails suggestion, Consumer<ProjectDetails> check) {
        return new ProjectDialog(owner, suggestion, check)
                .ask(folder -> chooseFolder("Folder of the project", folder).orElse(folder));
    }

    @Override
    public Optional<DiagramDetails> askForDiagram(String suggestedName, List<Template> templates,
                                                  Consumer<DiagramDetails> check) {
        return new DiagramDialog(owner, suggestedName, templates, check).ask();
    }

    @Override
    public Optional<String> askForText(String title, String label, String value, Consumer<String> check) {
        return TextDialog.askLine(owner, title, label, value, check);
    }

    @Override
    public Optional<String> askForDescription(String title, String value, Consumer<String> check) {
        return TextDialog.askLines(owner, title, value, check);
    }

    @Override
    public Optional<Interclass> editInterclass(String title, Interclass copy, Consumer<Interclass> check) {
        return new InterclassDialog(owner, title, copy, check).ask();
    }

    @Override
    public Optional<Connection> editConnection(String title, Connection connection, List<Interclass> boxes,
                                               Consumer<Connection> check) {
        return new ConnectionDialog(owner, title, connection, boxes, factory, check).ask();
    }

    @Override
    public Optional<ElementStyle> editStyle(ElementStyle style) {
        return new StyleDialog(owner, style).ask();
    }

    @Override
    public Optional<Template> chooseTemplate(TemplateGallery gallery, Consumer<Template> delete) {
        return new TemplateDialog(owner, gallery, delete).ask();
    }

    // ---- files ----

    @Override
    public Optional<Path> chooseProjectToOpen(Path folder) {
        JFileChooser chooser = chooser("Open project", folder);
        chooser.setFileFilter(projectFilter());
        return result(chooser, chooser.showOpenDialog(owner));
    }

    @Override
    public Optional<Path> chooseProjectToSave(Path suggestion) {
        return chooseToSave("Save project", suggestion, List.of(projectFilter()));
    }

    @Override
    public Optional<Path> chooseImageToSave(Path suggestion, List<ImageFormat> formats) {
        return chooseToSave("Export picture", suggestion, formats.stream()
                .map(f -> new FileNameExtensionFilter(f + " picture", f.getExtensions().toArray(String[]::new)))
                .toList());
    }

    /** If the user picked a type but typed no ending, the ending of that type is added. */
    private Optional<Path> chooseToSave(String title, Path suggestion, List<FileNameExtensionFilter> filters) {
        JFileChooser chooser = chooser(title, suggestion.getParent());
        filters.forEach(chooser::addChoosableFileFilter);
        chooser.setFileFilter(filters.getFirst());
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setSelectedFile(suggestion.toFile());
        return result(chooser, chooser.showSaveDialog(owner)).map(file -> {
            FileNameExtensionFilter filter = (FileNameExtensionFilter) chooser.getFileFilter();
            boolean hasEnding = filters.stream().anyMatch(f -> f.accept(file.toFile())) && !file.toFile().isDirectory();
            boolean isSuggestion = file.getFileName().equals(suggestion.getFileName());
            String ending = "." + filter.getExtensions()[0];
            if (isSuggestion && !filter.accept(file.toFile())) {
                return file.resolveSibling(file.getFileName().toString().replaceFirst("\\.\\w+$", "") + ending);
            }
            return hasEnding ? file : file.resolveSibling(file.getFileName() + ending);
        });
    }

    @Override
    public Optional<Path> chooseFolder(String title, Path folder) {
        JFileChooser chooser = chooser(title, folder);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setSelectedFile(folder.toFile());
        return result(chooser, chooser.showDialog(owner, "Choose"));
    }

    private static JFileChooser chooser(String title, Path folder) {
        JFileChooser chooser = new JFileChooser(folder == null ? null : folder.toFile());
        chooser.setDialogTitle(title);
        return chooser;
    }

    private static Optional<Path> result(JFileChooser chooser, int answer) {
        return answer == JFileChooser.APPROVE_OPTION ? Optional.of(chooser.getSelectedFile().toPath())
                : Optional.empty();
    }

    private static FileNameExtensionFilter projectFilter() {
        return new FileNameExtensionFilter("ClassyCraft project (*." + Serializer.PROJECT_EXTENSION + ")",
                Serializer.PROJECT_EXTENSION);
    }

    // ---- questions and messages ----

    @Override
    public boolean confirm(String title, String question, String yes) {
        return choose(title, question, List.of(yes, "Cancel")) == 0;
    }

    @Override
    public SaveChoice askToSave(String projectName) {
        int answer = choose("Unsaved changes", "The project \"" + projectName
                + "\" has changes that are not saved. Save them?", List.of("Save", "Don't save", "Cancel"));
        return answer < 0 ? SaveChoice.CANCEL : SaveChoice.values()[answer];
    }

    private int choose(String title, String question, List<String> answers) {
        return JOptionPane.showOptionDialog(owner, toComponent(question), title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, answers.toArray(), answers.getFirst());
    }

    /** @param messageType one of the message types of {@link JOptionPane} */
    public void showMessage(String title, String text, int messageType) {
        JOptionPane.showMessageDialog(owner, toComponent(text), title, messageType);
    }

    @Override
    public void showAbout() {
        JOptionPane.showMessageDialog(owner, toComponent("""
                ClassyCraft 1.0

                An editor for UML class diagrams that can save them, print them \
                and turn them into Java code.

                Built by Luka Savic and Marija Simić as a university project.
                Finished and polished afterwards by Luka Savic."""), "About ClassyCraft",
                JOptionPane.INFORMATION_MESSAGE, Icons.APPLICATION.icon(64));
    }

    /** A text area shows any text as it is, breaks long lines and lets the user copy an error. */
    private static Object toComponent(String text) {
        JTextArea area = new JTextArea(text);
        area.setName("message");
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setColumns(MESSAGE_COLUMNS);
        Font font = UIManager.getFont("Label.font");
        area.setFont(font);
        area.setSize(new Dimension(area.getPreferredSize().width, Short.MAX_VALUE));
        int lineHeight = area.getFontMetrics(font).getHeight();
        if (area.getPreferredSize().height <= MAX_MESSAGE_ROWS * lineHeight) {
            return area;
        }
        area.setRows(MAX_MESSAGE_ROWS);
        return new JScrollPane(area);
    }
}
