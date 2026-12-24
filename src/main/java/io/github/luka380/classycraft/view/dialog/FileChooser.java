package io.github.luka380.classycraft.view.dialog;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Lets the user pick a file or a folder. An empty answer means that the user cancelled. */
interface FileChooser {

    Optional<Path> chooseToOpen(String title, Path folder, FileNameExtensionFilter filter);

    /** @param filters the types of file that are possible; the first one is the usual one */
    Optional<Path> chooseToSave(String title, Path suggestion, List<FileNameExtensionFilter> filters);

    Optional<Path> chooseFolder(String title, Path folder);
}
