package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.controller.Dialogs.ProjectDetails;
import java.awt.BorderLayout;
import java.awt.Window;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Asks for the name, the author and the folder of a new project. */
class ProjectDialog extends FormDialog<ProjectDetails> {

    private final JTextField name;
    private final JTextField author;
    private final JTextField folderField = named(new JTextField(24), "folder");
    private Path folder;

    ProjectDialog(Window owner, ProjectDetails suggestion, Consumer<ProjectDetails> check) {
        super(owner, "New project", check);
        name = named(new JTextField(suggestion.name(), 24), "name");
        name.selectAll();
        author = named(new JTextField(suggestion.author(), 24), "author");
        folderField.setEditable(false);
        setFolder(suggestion.folder());
    }

    /** @param browse lets the user choose another folder; returns the old one if the user cancels */
    Optional<ProjectDetails> ask(UnaryOperator<Path> browse) {
        JPanel folderRow = new JPanel(new BorderLayout(6, 0));
        folderRow.add(folderField, BorderLayout.CENTER);
        folderRow.add(button("Browse...", "browse", () -> setFolder(browse.apply(folder))), BorderLayout.EAST);
        return ask(new FormPanel().addRow("Name:", name).addRow("Author:", author).addRow("Folder:", folderRow)
                .fill());
    }

    private void setFolder(Path folder) {
        this.folder = folder;
        folderField.setText(folder.toString());
    }

    @Override
    protected ProjectDetails read() {
        return new ProjectDetails(name.getText(), author.getText(), folder);
    }
}
