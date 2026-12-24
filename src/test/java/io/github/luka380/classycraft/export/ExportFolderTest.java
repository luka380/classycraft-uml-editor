package io.github.luka380.classycraft.export;

import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.storage.Fingerprint;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

/** What an export does to a folder that is already used. Nobody may lose a file that they worked on. */
class ExportFolderTest {

    private static final String MAIN = "shop/main/";

    @TempDir
    private Path target;

    private JavaExporter.Plan prepare(ClassyNode... classes) throws Exception {
        return new JavaExporter().prepare(project("P", pack("shop", diagram("Main", classes))), target);
    }

    private JavaExporter.Plan export(ClassyNode... classes) throws Exception {
        JavaExporter.Plan plan = prepare(classes);
        plan.run();
        return plan;
    }

    private Path file(String name) {
        return target.resolve("p").resolve(MAIN + name);
    }

    /** Every file and folder with its content. */
    private String content() throws IOException {
        TreeMap<String, String> all = new TreeMap<>();
        try (Stream<Path> files = Files.walk(target)) {
            for (Path path : files.toList()) {
                all.put(target.relativize(path).toString(), Files.isDirectory(path) ? "" : Files.readString(path));
            }
        }
        return all.toString();
    }

    @Test
    void unchangedFilesAreReplacedAndOldOnesRemoved() throws Exception {
        export(umlClass("Order"), umlClass("Old"));
        String first = Files.readString(file("Order.java"));
        JavaExporter.Plan plan = export(umlClass("Order", "-x: int"), umlClass("New"));
        assertEquals(List.of(), plan.getKept());
        assertEquals(2, plan.getCount());
        assertFalse(Files.exists(file("Old.java")));
        assertTrue(Files.exists(file("New.java")));
        assertFalse(first.equals(Files.readString(file("Order.java"))));
        try (Stream<Path> files = Files.walk(target).filter(Files::isRegularFile)) {
            assertEquals(3, files.count(), "two classes and the list of files");
        }
    }

    @Test
    void aFileThatWasFilledInStays() throws Exception {
        export(umlClass("Order"), umlClass("Old"));
        for (String name : List.of("Order.java", "Old.java")) {
            Files.writeString(file(name), Files.readString(file(name)).replace("{", "{ int mine;"));
        }
        String mine = Files.readString(file("Order.java"));

        JavaExporter.Plan plan = export(umlClass("Order", "-x: int"));
        assertEquals(List.of(MAIN + "Order.java", MAIN + "Old.java"), plan.getKept());
        assertEquals(1, plan.getCountNextToFiles());
        assertEquals(mine, Files.readString(file("Order.java")));
        assertTrue(Files.exists(file("Old.java")));
        assertTrue(Files.readString(file("Order.java.new")).contains("int x"));

        plan = export(umlClass("Order", "-x: int"));
        assertEquals(0, plan.getCountNextToFiles(), "the same code again is nothing new");
        assertTrue(Files.exists(file("Order.java.new")), "it still waits for the user");

        Files.writeString(file("Order.java.new"), "notes");
        export(umlClass("Order", "-y: int"));
        assertEquals("notes", Files.readString(file("Order.java.new")));
        assertTrue(Files.readString(file("Order.java.new2")).contains("int y"));

        Files.move(file("Order.java.new2"), file("Order.java"),
                StandardCopyOption.REPLACE_EXISTING);
        assertEquals(List.of(), export(umlClass("Order")).getKept(),
                "with the new code in it, the file belongs to the export again");
        assertFalse(Files.readString(file("Order.java")).contains("int y"));
    }

    @Test
    void filesOfOthersStayEvenIfTheyLookGenerated() throws Exception {
        export(umlClass("Order"));
        Files.writeString(file("Helper.java"), JavaExporter.FIRST_LINE + "\nclass Helper { }");
        Files.writeString(file("Bill.java"), "class Bill { }");
        JavaExporter.Plan plan = export(umlClass("Order"), umlClass("Bill"));
        assertEquals(List.of(MAIN + "Bill.java"), plan.getKept());
        assertEquals("class Bill { }", Files.readString(file("Bill.java")));
        assertTrue(Files.exists(file("Bill.java.new")));
        export();
        assertTrue(Files.exists(file("Helper.java")));
        assertTrue(Files.exists(file("Bill.java")));
        assertFalse(Files.exists(file("Order.java")));
    }

    /** Both names lead to the folder web_shop. */
    @Test
    void twoProjectsDoNotShareAFolder() throws Exception {
        new JavaExporter().prepare(project("Web shop", pack("a", diagram("d", umlClass("A")))), target).run();
        String before = content();
        String problem = assertThrows(IOException.class,
                () -> new JavaExporter().prepare(project("web_shop"), target)).getMessage();
        assertTrue(problem.contains("holds the code of the project \"Web shop\""), problem);
        assertEquals(before, content());
    }

    @Test
    void afterAFailureEverythingIsAsBefore() throws Exception {
        export(umlClass("Order"), umlClass("Old"));
        String before = content();
        JavaExporter.Plan plan = prepare(umlClass("Order", "-x: int"), umlClass("Bill"), umlClass("Zebra"));
        Files.writeString(file("Zebra.java"), "came in between");
        assertThrows(IOException.class, plan::run);
        Files.delete(file("Zebra.java"));
        assertEquals(before, content());

        plan = prepare(umlClass("Order", "-x: int"));
        Files.writeString(file("Old.java"), "changed in between");
        assertThrows(IOException.class, plan::run);
        assertEquals("changed in between", Files.readString(file("Old.java")));
        assertFalse(Files.readString(file("Order.java")).contains("int x"));

        Project more = project("P", pack("more", diagram("d", umlClass("A"))));
        JavaExporter.Plan blocked = new JavaExporter().prepare(more, target);
        Files.writeString(target.resolve("p/more"), "a file");
        String withFile = content();
        for (Executable attempt : List.<Executable>of(blocked::run, () -> new JavaExporter().prepare(more, target))) {
            String problem = assertThrows(IOException.class, attempt).getMessage();
            assertTrue(problem.contains("needs a folder with this name"), problem);
        }
        assertEquals(withFile, content());
    }

    @Test
    void aFolderThatCannotBeReadIsNoProblemOfTheExport() throws Exception {
        export(umlClass("Order"));
        Path secret = Files.createDirectory(target.resolve("p/secret"));
        assertTrue(secret.toFile().setReadable(false));
        try {
            export(umlClass("Bill"));
        } finally {
            assertTrue(secret.toFile().setReadable(true));
        }
        assertTrue(Files.exists(file("Bill.java")));
    }

    /** On a Mac and on Windows, the old file is in the way of the new one. */
    @Test
    void onlyTheCapitalLettersOfAClassChange() throws Exception {
        export(umlClass("Order"));
        assertEquals(List.of(), export(umlClass("ORDER")).getKept());
        try (Stream<Path> files = Files.list(file(""))) {
            assertEquals(List.of("ORDER.java"), files.map(f -> f.getFileName().toString()).toList());
        }
    }

    @Test
    void aStrangeListOfFilesDoesNoHarm() throws Exception {
        Path outside = Files.writeString(target.resolve("outside.txt"), "x");
        String hash = Fingerprint.of(outside);
        Files.createDirectories(target.resolve("p"));
        Files.writeString(target.resolve("p/.classycraft-export"),
                hash + "  ../outside.txt\n" + hash + "  " + outside + "\n" + hash + "  \0\nnonsense\n");
        export(umlClass("Order"));
        assertTrue(Files.exists(outside));
    }

    @Test
    void onlyFilesThatAnExportCouldHaveWrittenAreDeleted() throws Exception {
        export(umlClass("Order"));
        Path notes = Files.writeString(target.resolve("p/notes.txt"), "mine");
        Files.writeString(target.resolve("p/.classycraft-export"),
                Fingerprint.of(notes) + "  notes.txt\n", StandardOpenOption.APPEND);
        JavaExporter.Plan plan = export(umlClass("Bill"));
        assertTrue(Files.exists(notes));
        assertEquals(List.of(MAIN + "Order.java"), plan.getDeleted(), "what goes is named");
    }

    @Test
    void theExportNeverDeletesThroughALink() throws Exception {
        export(umlClass("Order"));
        Path outside = Files.createDirectory(target.resolve("outside"));
        Path victim = Files.writeString(outside.resolve("Victim.java"), "x");
        Files.createSymbolicLink(target.resolve("p/link"), outside);
        Files.writeString(target.resolve("p/.classycraft-export"),
                Fingerprint.of(victim) + "  link/Victim.java\n", StandardOpenOption.APPEND);
        export(umlClass("Order", "-x: int"));
        assertTrue(Files.exists(victim));
        assertTrue(Files.exists(target.resolve("p/link")));
    }

    @Test
    void theExportNeverWritesThroughALink() throws Exception {
        export(umlClass("Order"));
        Path outside = target.resolve("outside");
        Files.move(target.resolve("p/shop"), outside);
        Files.createSymbolicLink(target.resolve("p/shop"), outside);
        String before = content();
        for (ClassyNode changed : List.of(umlClass("Order", "-x: int"), umlClass("Bill"))) {
            String problem = assertThrows(IOException.class, () -> prepare(changed)).getMessage();
            assertTrue(problem.contains("is a link"), problem);
        }
        assertEquals(before, content());

        Files.delete(target.resolve("p/shop"));
        JavaExporter.Plan plan = prepare(umlClass("Order"));
        Files.createSymbolicLink(target.resolve("p/shop"), outside);
        assertThrows(IOException.class, plan::run, "the link came after the question");
        assertEquals(before, content());
    }

    @Test
    void theListOfFilesIsNoLink() throws Exception {
        export(umlClass("Order"));
        Path list = target.resolve("p/.classycraft-export");
        Path outside = Files.move(list, target.resolve("list"));
        Files.createSymbolicLink(list, outside);
        assertThrows(IOException.class, () -> prepare(umlClass("Order")));
        assertTrue(Files.isSymbolicLink(list));
    }

    /** A program that is killed cannot tidy up. */
    @Test
    void theRestOfAKilledExportIsRemoved() throws Exception {
        export(umlClass("Order"));
        Path rest = target.resolve("p/.classycraft-" + UUID.randomUUID());
        Files.createDirectory(rest);
        Files.writeString(rest.resolve("new0"), "class");
        Files.writeString(rest.resolve("old12"), "class");
        Path empty = Files.createDirectory(target.resolve("p/.classycraft-" + UUID.randomUUID()));

        Path otherName = Files.createDirectory(target.resolve("p/.classycraft-notes"));
        Files.writeString(otherName.resolve("new0"), "mine");
        Path otherFile = Files.createDirectory(target.resolve("p/.classycraft-" + UUID.randomUUID()));
        Files.writeString(otherFile.resolve("new0"), "mine");
        Files.writeString(otherFile.resolve("notes.txt"), "mine");
        Path outside = Files.createDirectory(target.resolve("outside"));
        Files.writeString(outside.resolve("new0"), "mine");
        Path link = Files.createSymbolicLink(target.resolve("p/.classycraft-" + UUID.randomUUID()), outside);
        Path withLink = Files.createDirectory(target.resolve("p/.classycraft-" + UUID.randomUUID()));
        Files.createSymbolicLink(withLink.resolve("new0"), outside);

        export(umlClass("Order"));
        assertFalse(Files.exists(rest));
        assertFalse(Files.exists(empty));
        for (Path stays : List.of(otherName.resolve("new0"), otherFile.resolve("new0"),
                otherFile.resolve("notes.txt"), outside.resolve("new0"), link, withLink.resolve("new0"))) {
            assertTrue(Files.exists(stays), stays.toString());
        }
    }

    @Test
    void theNumberOfFilesIsReported() throws Exception {
        assertEquals(1, export(umlClass("Order")).getCount());
        Files.writeString(file("Order.java"), "mine");
        assertEquals(0, export(umlClass("Order")).getCount());
        new JavaExporter().prepare(project("Empty"), target).run();
        assertFalse(Files.exists(target.resolve("empty")));
    }
}
