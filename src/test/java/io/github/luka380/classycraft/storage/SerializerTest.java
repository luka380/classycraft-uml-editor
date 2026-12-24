package io.github.luka380.classycraft.storage;

import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.RandomModels;
import io.github.luka380.classycraft.repository.Project;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SerializerTest {

    /** Would be started by a careless reader that creates the classes named in a file. */
    public static class Trap {

        static boolean sprung;

        public Trap() {
            sprung = true;
        }
    }

    @TempDir
    private Path folder;
    private final Serializer serializer = new Serializer();

    @Test
    void whatIsSavedCanBeOpened() throws IOException {
        for (int seed = 0; seed < 200; seed++) {
            Project project = new RandomModels(seed).project();
            Path file = folder.resolve("p" + seed + ".classyp");
            serializer.saveProject(project, file);
            assertFalse(project.isChanged());
            Project opened = serializer.openProject(file);
            assertEquals(Snapshot.of(project), Snapshot.of(opened), "seed " + seed);
            assertFalse(opened.isChanged());
            assertEquals(file, opened.getFile().orElseThrow());
        }
    }

    @Test
    void lettersOfAllLanguagesSurvive() throws IOException {
        Project project = project("Продавница šćž 店 \"<html>\"",
                pack("p", diagram("d", umlClass("Поруџбина", "-цена: int"))));
        Path file = folder.resolve("p.classyp");
        serializer.saveProject(project, file);
        assertEquals(Snapshot.of(project), Snapshot.of(serializer.openProject(file)));
    }

    // ---- files that somebody else made ----

    private static String projectWith(String elements) {
        return """
                {"format":"classycraft-project","version":1,"project":{"name":"P","author":"A","children":[
                {"kind":"package","name":"p","children":[{"kind":"diagram","name":"d","elements":[%s]}]}]}}"""
                .formatted(elements);
    }

    private static String box(String name, String more) {
        return "{\"kind\":\"box\",\"type\":\"CLASS\",\"name\":\"" + name
                + "\",\"visibility\":\"PUBLIC\",\"x\":1,\"y\":1" + more + "}";
    }

    private static String connection(String type, String from, String to, String more) {
        return "{\"kind\":\"connection\",\"type\":\"" + type + "\",\"from\":\"" + from + "\",\"to\":\"" + to + "\""
                + more + "}";
    }

    private static String style(String line, int fontSize) {
        return ",\"style\":{\"line\":\"" + line + "\",\"fill\":\"#ffffff\",\"lineWidth\":1,"
                + "\"font\":\"Serif\",\"fontSize\":" + fontSize + "}";
    }

    static Stream<Arguments> badFiles() {
        String trap = Trap.class.getName();
        String good = projectWith(box("A", ""));
        return Stream.of(
                Arguments.of("empty", ""),
                Arguments.of("null", "null"),
                Arguments.of("an array", "[]"),
                Arguments.of("not JSON", "PK\u0003\u0004 something else"),
                Arguments.of("half a file", good.substring(0, good.length() / 2)),
                Arguments.of("text after the end", good + "{}"),
                Arguments.of("another JSON file", "{\"name\":\"left-pad\"}"),
                Arguments.of("no project", "{\"format\":\"classycraft-project\",\"version\":1}"),
                Arguments.of("a template", good.replace("classycraft-project", "classycraft-template")),
                Arguments.of("a newer version", good.replace("\"version\":1", "\"version\":2")),
                Arguments.of("an unknown field", good.replace("\"author\"", "\"owner\"")),
                Arguments.of("the same field twice", good.replace("\"name\":\"P\"", "\"name\":\"P\",\"name\":\"Q\"")),
                Arguments.of("an empty entry", projectWith("null")),
                Arguments.of("a class name as kind", good.replace("\"box\"", "\"" + trap + "\"")),
                Arguments.of("@class", good.replace("\"kind\":\"box\"", "\"@class\":\"" + trap + "\"")),
                Arguments.of("a class name next to kind", good.replace("\"kind\":\"box\"",
                        "\"kind\":\"box\",\"@class\":\"" + trap + "\"")),
                Arguments.of("a class name in an array", good
                        .replace("{\"kind\":\"box\"", "[\"" + trap + "\",{}],{\"kind\":\"box\"")),
                Arguments.of("two classes with one name", projectWith(box("A", "") + "," + box("A", ""))),
                Arguments.of("a box without a name", projectWith(box("A", "").replace("\"name\":\"A\",", ""))),
                Arguments.of("a name that is no Java name", projectWith(box("A { static { } }", ""))),
                Arguments.of("code in a type", projectWith(box("A",
                        ",\"attributes\":[{\"visibility\":\"PRIVATE\",\"name\":\"x\","
                        + "\"type\":\"int x; static { } int\",\"isStatic\":false}]"))),
                Arguments.of("a control character", good.replace("\"name\":\"d\"", "\"name\":\"d\\u0000\"")),
                Arguments.of("a wrong enum value", good.replace("CLASS", "TABLE")),
                Arguments.of("a number as enum value", good.replace("\"CLASS\"", "0")),
                Arguments.of("a colour that is none", projectWith(box("A", style("red", 12)))),
                Arguments.of("a huge font", projectWith(box("A", style("#000000", 99999)))),
                Arguments.of("a number that is too large", good.replace("\"x\":1", "\"x\":99999999999999999999")),
                Arguments.of("a connection to nothing",
                        projectWith(box("A", "") + "," + connection("DEPENDENCY", "A", "B", ""))),
                Arguments.of("a class that is its own parent",
                        projectWith(box("A", "") + "," + connection("GENERALIZATION", "A", "A", ""))),
                Arguments.of("a circle of parents", projectWith(box("A", "") + "," + box("B", "") + ","
                        + connection("GENERALIZATION", "A", "B", "") + ","
                        + connection("GENERALIZATION", "B", "A", ""))),
                Arguments.of("an association without attribute", projectWith(box("A", "") + "," + box("B", "") + ","
                        + connection("AGGREGATION", "A", "B", ""))),
                Arguments.of("very deep nesting", "{\"format\":" + "[".repeat(100_000)),
                Arguments.of("packages in packages without end", "{\"format\":\"classycraft-project\",\"version\":1,"
                        + "\"project\":{\"name\":\"P\",\"author\":\"A\",\"children\":["
                        + "{\"kind\":\"package\",\"name\":\"p\",\"children\":[".repeat(300) + "]}".repeat(300) + "]}}"),
                Arguments.of("a very long name", good.replace("\"name\":\"P\"",
                        "\"name\":\"" + "x".repeat(5_000_000) + "\"")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("badFiles")
    void aBadFileGivesAMessageAndNothingElse(String what, String content) throws IOException {
        Path file = folder.resolve("bad.classyp");
        Files.writeString(file, content);
        IOException problem = assertTimeoutPreemptively(Duration.ofSeconds(10),
                () -> assertThrows(FileFormatException.class, () -> serializer.openProject(file)));
        assertTrue(problem.getMessage().endsWith("."), problem.getMessage());
        assertTrue(problem.getMessage().length() < 400, problem.getMessage());
        assertFalse(problem.getMessage().contains("com.fasterxml"), problem.getMessage());
        assertFalse(Trap.sprung);
    }

    /** Shows that the broken examples above are only refused because of what is broken in them. */
    @Test
    void theSameFileWithoutTheFaultIsAccepted() throws IOException {
        Path file = folder.resolve("good.classyp");
        Files.writeString(file, projectWith(box("A", style("#00ff00", 12)) + "," + box("B", "") + ","
                + connection("GENERALIZATION", "A", "B", "") + "," + connection("DEPENDENCY", "A", "B", "")));
        assertEquals(6, serializer.openProject(file).stream().skip(1).count());
    }

    /** Whatever happens to a file on its way, the answer is a project or a message, never a crash. */
    @Test
    void randomDamageNeverCrashes() throws IOException {
        int refused = 0;
        for (int seed = 0; seed < 1500; seed++) {
            RandomModels random = new RandomModels(seed);
            byte[] content = serializer.toBytes(new RandomModels(seed % 10).project());
            for (int i = 0; i < 1 + random.number(4); i++) {
                content[random.number(content.length)] = (byte) random.number(256);
            }
            try {
                serializer.readProject(content);
            } catch (FileFormatException expected) {
                refused++;
            }
        }
        assertTrue(refused > 500, "only " + refused + " files were refused");
    }

    @Test
    void aFileThatIsTooLargeIsNotRead() throws IOException {
        Path file = folder.resolve("large.classyp");
        Files.write(file, new byte[21_000_000]);
        String message = assertThrows(IOException.class, () -> serializer.openProject(file)).getMessage();
        assertTrue(message.contains("larger than 20 MB"), message);
    }

    @Test
    void missingFilesAndFoldersAreReported() {
        assertThrows(NoSuchFileException.class, () -> serializer.openProject(folder.resolve("none.classyp")));
        assertThrows(FileFormatException.class, () -> serializer.openProject(folder));
    }

    // ---- saving ----

    @Test
    void savingReplacesTheWholeFileAndLeavesNothingBehind() throws IOException {
        Path file = folder.resolve("p.classyp");
        Files.writeString(file, "x".repeat(100_000));
        serializer.saveProject(project("P"), file);
        assertEquals("P", serializer.openProject(file).getName());
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @Test
    void ifSavingFailsTheOldFileIsUnchanged() throws IOException {
        Path file = folder.resolve("p.classyp");
        Project project = project("P");
        serializer.saveProject(project, file);
        byte[] before = Files.readAllBytes(file);
        project.setState(5);
        assertTrue(file.toFile().setWritable(false));
        assertThrows(IOException.class, () -> serializer.saveProject(project, file));
        assertTrue(project.isChanged(), "a project that was not saved must stay marked");
        assertTrue(file.toFile().setWritable(true));
        assertTrue(folder.toFile().setWritable(false));
        try {
            assertThrows(IOException.class, () -> serializer.saveProject(project, file));
        } finally {
            assertTrue(folder.toFile().setWritable(true));
        }
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    /** The content is read back before the file is touched. */
    @Test
    void aProjectThatCouldNotBeOpenedAgainIsNotSaved() throws IOException {
        Path file = folder.resolve("p.classyp");
        Files.writeString(file, "old");
        // Around the controllers, the model can be brought into a state that no file may have.
        Project project = project("P", pack("p", diagram("d", umlClass("A"), umlClass("B"))));
        project.stream().filter(n -> n.getName().equals("B")).findFirst().orElseThrow().setName("A");
        assertThrows(IOException.class, () -> serializer.saveProject(project, file));
        assertEquals("old", Files.readString(file));
    }

    @Test
    void aLinkStaysALink() throws IOException {
        Path real = folder.resolve("real.classyp");
        Files.writeString(real, "old");
        Path link = Files.createSymbolicLink(folder.resolve("link.classyp"), real);
        serializer.saveProject(project("P"), link);
        assertTrue(Files.isSymbolicLink(link));
        assertTrue(Files.readString(real).startsWith("{"));
    }

    @Test
    void theFileStaysReadableForOthers() throws IOException {
        Path file = folder.resolve("p.classyp");
        Files.writeString(file, "old");
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));
        serializer.saveProject(project("P"), file);
        assertEquals("rw-r--r--", PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
    }

    @Test
    void contentIsUtf8Json() throws IOException {
        assertTrue(new String(serializer.toBytes(project("Šta")), StandardCharsets.UTF_8).contains("\"Šta\""));
    }
}
