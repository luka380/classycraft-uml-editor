package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.storage.Fingerprint;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Remembers what an export wrote, in a small file next to the code. Only a file that still has
 * exactly this content belongs to the export and may be replaced or deleted by the next one.
 */
final class ExportManifest {

    static final String FILE_NAME = ".classycraft-export";

    private static final String HEADING = "# Written by ClassyCraft to know which files here you have changed.";
    private static final String PROJECT = "# project: ";
    /** The export only writes Java files, so a line about any other file is not from it. */
    private static final Pattern ENTRY = Pattern.compile("([0-9a-f]{64})  (.+\\.java(?:\\.new\\d*)?)");

    private final Path folder;
    private final String projectName;
    private final Map<String, String> entries = new TreeMap<>();

    ExportManifest(Path folder, String projectName) {
        this.folder = folder;
        this.projectName = projectName;
    }

    /**
     * Lines that make no sense are skipped; their files then count as files of the user. The list can
     * come from somebody else, so it must not lead out of the folder, not even through a link.
     */
    static ExportManifest read(Path folder) throws IOException {
        Path file = folder.resolve(FILE_NAME);
        if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
            return new ExportManifest(folder, "");
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException(file + " is not a file of ClassyCraft. Remove it or choose another folder.");
        }
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        ExportManifest manifest = new ExportManifest(folder, text.lines().filter(l -> l.startsWith(PROJECT))
                .map(l -> l.substring(PROJECT.length())).findFirst().orElse(""));
        text.lines().map(ENTRY::matcher).filter(Matcher::matches).filter(m -> manifest.isInside(m.group(2)))
                .forEach(m -> manifest.put(m.group(2), m.group(1)));
        return manifest;
    }

    private boolean isInside(String path) {
        try {
            Path place = folder.getFileSystem().getPath(path);
            return place.getRoot() == null && !place.startsWith("..")
                    && place.normalize().toString().replace('\\', '/').equals(path)
                    && RealFolders.findObstacle(folder, folder.resolve(place).getParent()).isEmpty();
        } catch (InvalidPathException e) {
            return false;
        }
    }

    byte[] toBytes() {
        StringBuilder text = new StringBuilder(HEADING).append('\n').append(PROJECT).append(projectName).append('\n');
        entries.forEach((path, fingerprint) -> text.append(fingerprint).append("  ").append(path).append('\n'));
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** The project that the folder belongs to, or an empty text if nothing was exported to it. */
    String getProjectName() {
        return projectName;
    }

    Map<String, String> getEntries() {
        return entries;
    }

    /** @param path the place of the file below the folder, with slashes */
    void put(String path, String fingerprint) {
        entries.put(path, fingerprint);
    }

    /** Whether something is in this place, even if it is only a broken link. */
    boolean isTaken(String path) {
        return Files.exists(folder.resolve(path), LinkOption.NOFOLLOW_LINKS);
    }

    boolean hasContent(String path, String fingerprint) throws IOException {
        Path file = folder.resolve(path);
        return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) && Fingerprint.of(file).equals(fingerprint);
    }

    /** Whether the file is still as the export wrote it. */
    boolean isUnchanged(String path) throws IOException {
        return entries.containsKey(path) && hasContent(path, entries.get(path));
    }

    /**
     * Finds the unchanged file in a place. Where capital letters make no difference, it can have
     * another name: {@code Order.java} is in the way of {@code order.java}.
     */
    Optional<String> findUnchanged(String path) throws IOException {
        if (isUnchanged(path)) {
            return Optional.of(path);
        }
        for (String other : entries.keySet()) {
            if (other.equalsIgnoreCase(path) && isUnchanged(other)
                    && Files.isSameFile(folder.resolve(other), folder.resolve(path))) {
                return Optional.of(other);
            }
        }
        return Optional.empty();
    }
}
