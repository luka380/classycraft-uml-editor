package io.github.luka380.classycraft.storage;

import java.nio.charset.StandardCharsets;

/** Makes file names from the names that people give to projects, diagrams and templates. */
public final class FileNames {

    /** Most systems allow 255 bytes; this leaves room for an ending. */
    private static final int MAX_BYTES = 200;

    private FileNames() {
    }

    /** Only harmless characters remain, so a name can never lead to another folder. */
    public static String of(String name) {
        String safe = name.replaceAll("[^\\p{L}\\p{N} _-]", "_");
        while (safe.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            safe = safe.substring(0, safe.offsetByCodePoints(safe.length(), -1));
        }
        return safe;
    }
}
