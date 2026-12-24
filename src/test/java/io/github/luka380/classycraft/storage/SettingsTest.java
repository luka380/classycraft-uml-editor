package io.github.luka380.classycraft.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {

    @TempDir
    private Path home;

    @Test
    void authorAndFolderAreRemembered() throws IOException {
        Path file = home.resolve("deep/settings.properties");
        Settings settings = new Settings(file);
        settings.load();
        assertEquals(System.getProperty("user.name"), settings.getAuthor());
        settings.setAuthor("Marija Simić");
        settings.setFolder(home);

        Settings later = new Settings(file);
        later.load();
        assertEquals("Marija Simić", later.getAuthor());
        assertEquals(home, later.getFolder());
    }

    @Test
    void aFolderThatIsGoneIsNotUsed() throws IOException {
        Settings settings = new Settings(home.resolve("s"));
        settings.setFolder(home.resolve("gone"));
        assertEquals(Path.of(System.getProperty("user.home")), settings.getFolder());
    }

    @Test
    void aDamagedFileIsReported() throws IOException {
        Path file = home.resolve("s");
        Files.writeString(file, "author=\\u12");
        assertThrows(IOException.class, () -> new Settings(file).load());
    }
}
