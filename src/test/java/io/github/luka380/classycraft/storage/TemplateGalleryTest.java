package io.github.luka380.classycraft.storage;

import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TemplateGalleryTest {

    @TempDir
    private Path home;
    private Path folder;
    private TemplateGallery gallery;

    @BeforeEach
    void start() {
        folder = home.resolve("templates");
        gallery = new TemplateGallery(new Serializer(), folder);
    }

    private List<String> names() throws IOException {
        return gallery.getTemplates().stream().map(Template::name).toList();
    }

    @Test
    void theBuiltInTemplatesCanBeLoaded() throws IOException {
        assertEquals(List.of("Abstract factory", "Command", "Composite", "Observer", "State", "Strategy"), names());
        for (Template template : gallery.getTemplates()) {
            Diagram diagram = gallery.load(template);
            assertTrue(diagram.getInterclasses().size() >= 3, template.name());
            assertFalse(diagram.getConnections().isEmpty(), template.name());
            assertFalse(diagram.getDescription().isEmpty(), template.name());
            assertThrows(IOException.class, () -> gallery.delete(template));
        }
    }

    @Test
    void ownTemplatesAreSavedReplacedAndDeleted() throws IOException {
        gallery.save("Mine", diagram("d", umlClass("A")));
        assertTrue(gallery.exists("Mine"));
        gallery.save("Mine", diagram("d", umlClass("A"), umlClass("B")));
        Template mine = gallery.getTemplates().getFirst();
        assertEquals("Mine", mine.name());
        assertEquals(2, gallery.load(mine).getInterclasses().size());
        gallery.delete(mine);
        assertFalse(gallery.exists("Mine"));
        assertEquals(6, names().size());
    }

    @Test
    void aNameCannotLeadToAnotherFolder() throws IOException {
        gallery.save("../../evil", diagram("d"));
        gallery.save("C:\\evil", diagram("d"));
        try (var files = Files.walk(home)) {
            assertTrue(files.filter(Files::isRegularFile).allMatch(f -> f.getParent().equals(folder)));
        }
    }

    @Test
    void aDamagedTemplateIsReportedWhenItIsUsed() throws IOException {
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("Broken.classyt"), "{");
        assertThrows(FileFormatException.class, () -> gallery.load(gallery.getTemplates().getFirst()));
    }
}
