package io.github.luka380.classycraft.storage;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.storage.FileFormat.ProjectFile;
import io.github.luka380.classycraft.storage.FileFormat.TemplateFile;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.function.Supplier;

/** Saves and opens projects and templates as JSON. */
public class Serializer {

    public static final String PROJECT_EXTENSION = "classyp";
    public static final String TEMPLATE_EXTENSION = "classyt";

    static final int MAX_FILE_SIZE = 20_000_000;
    private static final int MAX_NESTING = 100;
    private static final int MAX_STRING = 10_000;

    private final ObjectMapper mapper = createMapper();

    private static ObjectMapper createMapper() {
        JsonFactory factory = JsonFactory.builder()
                .streamReadConstraints(StreamReadConstraints.builder()
                        .maxNestingDepth(MAX_NESTING).maxStringLength(MAX_STRING).maxNameLength(MAX_STRING).build())
                .build();
        return JsonMapper.builder(factory)
                .enable(SerializationFeature.INDENT_OUTPUT)
                .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .build();
    }

    /**
     * Saves a project. The new content is read back before it replaces the old file, so a file that
     * was saved can always be opened.
     */
    public void saveProject(Project project, Path file) throws IOException {
        byte[] content = toBytes(project);
        AtomicFile.write(file, content);
        project.markSaved(file, Fingerprint.of(content));
    }

    public Project openProject(Path file) throws IOException {
        byte[] content = readLimited(file);
        Project project = readProject(content);
        project.markSaved(file, Fingerprint.of(content));
        return project;
    }

    byte[] toBytes(Project project) throws IOException {
        byte[] content = mapper.writeValueAsBytes(
                new ProjectFile(FileFormat.PROJECT, FileFormat.VERSION, ModelWriter.toData(project)));
        requireSize(content.length);
        readProject(content);
        return content;
    }

    Project readProject(byte[] content) throws FileFormatException {
        ProjectFile file = parse(content, ProjectFile.class);
        requireFormat(file.format(), FileFormat.PROJECT, file.version(), file.project());
        return build(() -> new ModelReader().toProject(file.project()));
    }

    void saveTemplate(Diagram diagram, Path file) throws IOException {
        byte[] content = mapper.writeValueAsBytes(
                new TemplateFile(FileFormat.TEMPLATE, FileFormat.VERSION, ModelWriter.toData(diagram)));
        requireSize(content.length);
        readTemplate(content);
        AtomicFile.write(file, content);
    }

    Diagram openTemplate(Path file) throws IOException {
        return readTemplate(readLimited(file));
    }

    Diagram readTemplate(byte[] content) throws FileFormatException {
        TemplateFile file = parse(content, TemplateFile.class);
        requireFormat(file.format(), FileFormat.TEMPLATE, file.version(), file.diagram());
        return build(() -> new ModelReader().toDiagram(file.diagram()));
    }

    private static byte[] readLimited(Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new NoSuchFileException("The file " + file + " does not exist.");
        }
        if (!Files.isRegularFile(file)) {
            throw new FileFormatException(file + " is not a file.");
        }
        try (InputStream in = Files.newInputStream(file)) {
            byte[] content = in.readNBytes(MAX_FILE_SIZE + 1);
            requireSize(content.length);
            return content;
        }
    }

    private static void requireSize(int size) throws FileFormatException {
        if (size > MAX_FILE_SIZE) {
            throw new FileFormatException("The file is larger than " + MAX_FILE_SIZE / 1_000_000 + " MB.");
        }
    }

    private <T> T parse(byte[] content, Class<T> type) throws FileFormatException {
        T value;
        try {
            value = mapper.readValue(content, type);
        } catch (JsonProcessingException e) {
            String place = e.getLocation() == null ? "" : " The problem is near line " + e.getLocation().getLineNr()
                    + ", column " + e.getLocation().getColumnNr() + ".";
            throw new FileFormatException("The file is damaged or was not made by ClassyCraft." + place);
        } catch (IOException e) {
            throw new FileFormatException("The file is damaged: " + e.getMessage());
        }
        if (value == null) {
            throw new FileFormatException("The file is empty.");
        }
        return value;
    }

    private static void requireFormat(String format, String expected, int version, Object content)
            throws FileFormatException {
        if (!expected.equals(format) || content == null) {
            throw new FileFormatException("This is not a ClassyCraft "
                    + expected.substring(expected.indexOf('-') + 1) + " file.");
        }
        if (version != FileFormat.VERSION) {
            throw new FileFormatException("The file has version " + version + ". This ClassyCraft reads version "
                    + FileFormat.VERSION + ".");
        }
    }

    /** Builds the model. Whatever is wrong with the content becomes a message for the user. */
    private static <T> T build(Supplier<T> builder) throws FileFormatException {
        try {
            return builder.get();
        } catch (ValidationException e) {
            throw new FileFormatException("The file has content that ClassyCraft does not allow. " + e.getMessage());
        } catch (RuntimeException e) {
            // The checks above know the usual damage. Whatever else a file contains, it must not stop the program.
            throw new FileFormatException("The file is damaged or was not made by ClassyCraft.");
        }
    }
}
