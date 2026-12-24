package io.github.luka380.classycraft.view.dialog;

import java.awt.Window;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** The file windows of Swing, which look like the rest of the application. */
class SwingFileChooser implements FileChooser {

    private final Window owner;

    SwingFileChooser(Window owner) {
        this.owner = owner;
    }

    @Override
    public Optional<Path> chooseToOpen(String title, Path folder, FileNameExtensionFilter filter) {
        JFileChooser chooser = chooser(title, folder);
        chooser.setFileFilter(filter);
        return result(chooser, chooser.showOpenDialog(owner));
    }

    /** If the user picked a type but typed no ending, the ending of that type is added. */
    @Override
    public Optional<Path> chooseToSave(String title, Path suggestion, List<FileNameExtensionFilter> filters) {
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
}
