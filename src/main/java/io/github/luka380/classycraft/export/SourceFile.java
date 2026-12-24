package io.github.luka380.classycraft.export;

import java.nio.file.Path;

/** A generated Java file that has not been written yet. */
public record SourceFile(String packageName, String className, String code) {

    /** The place of the file below the source folder. */
    public Path path() {
        return Path.of(packageName.replace('.', '/'), className + ".java");
    }
}
