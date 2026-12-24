package io.github.luka380.classycraft.repository;

import java.nio.file.Path;
import java.util.Optional;

/**
 * A project with an author and a folder for its files.
 *
 * <p>The project also knows whether it differs from its file. Every executed command gives it a
 * new state number and undo gives the old number back, so undoing up to the last save makes the
 * project "saved" again.
 */
public class Project extends ClassyNodeComposite {

    private static final long NEVER_SAVED = -1;

    private String author;
    private Path folder;
    private Path file;
    private String fingerprint;
    private long state;
    private long savedState = NEVER_SAVED;

    public Project(String name, String author) {
        super(name);
        this.author = checkAuthor(author);
    }

    @Override
    public String getKind() {
        return "project";
    }

    @Override
    public boolean accepts(ClassyNode child) {
        return child instanceof PackageNode;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = checkAuthor(author);
        publishChange();
    }

    public static String checkAuthor(String author) {
        String trimmed = author == null ? "" : author.strip();
        if (trimmed.isEmpty()) {
            throw new ValidationException("The author cannot be empty.");
        }
        return Names.requireText(trimmed, "author", Limits.NAME_LENGTH);
    }

    /** The folder for the project file, exported pictures and exported code, if one was chosen. */
    public Optional<Path> getFolder() {
        return Optional.ofNullable(folder);
    }

    /** The folder is a setting of this computer. It is not saved in the project file. */
    public void setFolder(Path folder) {
        this.folder = folder;
        publishChange();
    }

    public Optional<Path> getFile() {
        return Optional.ofNullable(file);
    }

    public boolean isChanged() {
        return state != savedState;
    }

    /** @param contentFingerprint stands for the content of the file as it was read or written */
    public void markSaved(Path savedFile, String contentFingerprint) {
        file = savedFile;
        fingerprint = contentFingerprint;
        folder = savedFile.toAbsolutePath().getParent();
        savedState = state;
        publishChange();
    }

    /** Stands for the content that the file had when this project last read or wrote it. */
    public Optional<String> getFingerprint() {
        return Optional.ofNullable(fingerprint);
    }

    /** Called when another project has taken over the file. This one is then not saved anywhere. */
    public void forgetFile() {
        file = null;
        fingerprint = null;
        savedState = NEVER_SAVED;
        publishChange();
    }

    public long getState() {
        return state;
    }

    public void setState(long state) {
        boolean before = isChanged();
        this.state = state;
        if (before != isChanged()) {
            publishChange();
        }
    }
}
