package io.github.luka380.classycraft.view.dialog;

import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.swing.filechooser.FileNameExtensionFilter;

/** The file windows of the operating system. Only a Mac can also choose folders with them. */
class SystemFileChooser implements FileChooser {

    /** Tells a Mac that the window is for folders. */
    private static final String FOLDER_MODE = "apple.awt.fileDialogForDirectories";

    private final Frame owner;

    SystemFileChooser(Frame owner) {
        this.owner = owner;
    }

    @Override
    public Optional<Path> chooseToOpen(String title, Path folder, FileNameExtensionFilter filter) {
        FileDialog dialog = new FileDialog(owner, title, FileDialog.LOAD);
        dialog.setDirectory(folder.toString());
        dialog.setFilenameFilter((parent, name) -> filter.accept(new File(parent, name)));
        return show(dialog);
    }

    /** These windows have no list of types, so the controller adds the usual ending if there is none. */
    @Override
    public Optional<Path> chooseToSave(String title, Path suggestion, List<FileNameExtensionFilter> filters) {
        FileDialog dialog = new FileDialog(owner, title, FileDialog.SAVE);
        dialog.setDirectory(suggestion.getParent().toString());
        dialog.setFile(suggestion.getFileName().toString());
        return show(dialog);
    }

    @Override
    public Optional<Path> chooseFolder(String title, Path folder) {
        FileDialog dialog = new FileDialog(owner, title, FileDialog.LOAD);
        dialog.setDirectory(folder.toString());
        System.setProperty(FOLDER_MODE, "true");
        try {
            return show(dialog);
        } finally {
            System.clearProperty(FOLDER_MODE);
        }
    }

    private static Optional<Path> show(FileDialog dialog) {
        dialog.setVisible(true);
        Optional<Path> chosen = Optional.ofNullable(dialog.getFile())
                .map(name -> Path.of(dialog.getDirectory(), name));
        dialog.dispose();
        return chosen;
    }
}
