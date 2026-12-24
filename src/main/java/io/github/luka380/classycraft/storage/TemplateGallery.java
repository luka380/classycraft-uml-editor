package io.github.luka380.classycraft.storage;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Names;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * The diagrams a user can start from. Some come with the application; the user's own are kept in a
 * folder in the home directory, because the inside of a jar cannot be written.
 */
public class TemplateGallery {

    private static final List<String> BUILT_IN =
            List.of("Abstract factory", "Command", "Composite", "Observer", "State", "Strategy");

    /** @param file where the template is, or {@code null} if it comes with the application */
    public record Template(String name, Path file) {

        public boolean isBuiltIn() {
            return file == null;
        }

        @Override
        public String toString() {
            return isBuiltIn() ? name + " (built in)" : name;
        }
    }

    private final Serializer serializer;
    private final Path folder;

    public TemplateGallery(Serializer serializer, Path folder) {
        this.serializer = serializer;
        this.folder = folder;
    }

    /** The user's own templates first, then the built-in ones. */
    public List<Template> getTemplates() throws IOException {
        List<Template> templates = new ArrayList<>();
        if (Files.isDirectory(folder)) {
            String ending = "." + Serializer.TEMPLATE_EXTENSION;
            try (Stream<Path> files = Files.list(folder)) {
                files.filter(f -> f.getFileName().toString().endsWith(ending)).sorted().forEach(f -> {
                    String name = f.getFileName().toString();
                    templates.add(new Template(name.substring(0, name.length() - ending.length()), f));
                });
            }
        }
        BUILT_IN.forEach(name -> templates.add(new Template(name, null)));
        return templates;
    }

    /** Reads a fresh copy of the template, which the caller may change. */
    public Diagram load(Template template) throws IOException {
        if (!template.isBuiltIn()) {
            return serializer.openTemplate(template.file());
        }
        String resource = "/templates/" + template.name().toLowerCase(Locale.ROOT).replace(' ', '-')
                + "." + Serializer.TEMPLATE_EXTENSION;
        try (InputStream in = TemplateGallery.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("The template " + template.name() + " is missing from the application.");
            }
            return serializer.readTemplate(in.readAllBytes());
        }
    }

    public boolean exists(String name) {
        return Files.exists(fileFor(name));
    }

    /** Saves a diagram as a template and replaces an older template with that name. */
    public void save(String name, Diagram diagram) throws IOException {
        serializer.saveTemplate(diagram, fileFor(name));
    }

    public void delete(Template template) throws IOException {
        if (template.isBuiltIn()) {
            throw new IOException("A built-in template cannot be deleted.");
        }
        Files.deleteIfExists(template.file());
    }

    /** Only harmless characters go into the file name, so a name can never lead to another folder. */
    private Path fileFor(String name) {
        String safe = Names.requireName(name).replaceAll("[^\\p{L}\\p{N} _-]", "_");
        return folder.resolve(safe + "." + Serializer.TEMPLATE_EXTENSION);
    }
}
