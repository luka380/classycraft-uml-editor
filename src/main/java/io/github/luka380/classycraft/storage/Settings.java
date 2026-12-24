package io.github.luka380.classycraft.storage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Properties;

/** What the application remembers between two runs: the last author and the last folder. */
public class Settings {

    private static final String AUTHOR = "author";
    private static final String FOLDER = "folder";

    private final Path file;
    private final Properties values = new Properties();

    public Settings(Path file) {
        this.file = file;
    }

    /** A missing file is normal on the first start; the defaults are used then. */
    public void load() throws IOException {
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                values.load(in);
            } catch (IllegalArgumentException e) {
                throw new IOException("The settings file " + file + " is damaged.", e);
            }
        }
    }

    public String getAuthor() {
        return values.getProperty(AUTHOR, System.getProperty("user.name", ""));
    }

    /** The folder where the last file was saved or opened, or the home directory. */
    public Path getFolder() {
        try {
            Path folder = Path.of(values.getProperty(FOLDER, ""));
            if (folder.isAbsolute() && Files.isDirectory(folder)) {
                return folder;
            }
        } catch (InvalidPathException e) {
            // A damaged setting is treated like a missing one.
        }
        return Path.of(System.getProperty("user.home"));
    }

    public void setAuthor(String author) throws IOException {
        set(AUTHOR, author);
    }

    public void setFolder(Path folder) throws IOException {
        set(FOLDER, folder.toAbsolutePath().toString());
    }

    private void set(String key, String value) throws IOException {
        if (!value.equals(values.setProperty(key, value))) {
            ByteArrayOutputStream content = new ByteArrayOutputStream();
            values.store(content, "ClassyCraft settings");
            AtomicFile.write(file, content.toByteArray());
        }
    }
}
