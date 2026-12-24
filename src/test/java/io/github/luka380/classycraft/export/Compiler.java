package io.github.luka380.classycraft.export;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/** Compiles exported code with the real Java compiler. */
final class Compiler {

    private Compiler() {
    }

    /** @return the errors of the compiler, or an empty text if everything compiled */
    static String compile(Path sourceFolder, Path classFolder) throws IOException {
        List<Path> sources;
        try (Stream<Path> files = Files.walk(sourceFolder)) {
            sources = files.filter(f -> f.toString().endsWith(".java")).toList();
        }
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StringWriter messages = new StringWriter();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            Files.createDirectories(classFolder);
            List<String> options = List.of("-proc:none", "-Xlint:none", "-nowarn", "-d", classFolder.toString());
            boolean success = compiler.getTask(messages, files, null, options, null,
                    files.getJavaFileObjectsFromPaths(sources)).call();
            return success ? "" : "javac failed:\n" + messages;
        }
    }
}
