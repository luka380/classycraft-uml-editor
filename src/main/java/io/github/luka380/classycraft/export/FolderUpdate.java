package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.storage.Fingerprint;
import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Changes several files of a folder together: either everything happens or nothing. The new files
 * are first written completely to a folder of their own. Old files are moved out of the way and
 * only deleted at the very end, so that every step can be taken back.
 */
final class FolderUpdate {

    /** Something that takes back one step. */
    private interface Step {

        void run() throws IOException;
    }

    private static final String WORK_FOLDER = ".classycraft-";
    private static final Pattern LEFTOVER = Pattern.compile(
            Pattern.quote(WORK_FOLDER) + "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}");
    private static final Pattern WORK_FILE = Pattern.compile("(new|old)\\d+");

    private final Path folder;
    private final Map<String, byte[]> written = new LinkedHashMap<>();
    private final Map<String, String> removed = new LinkedHashMap<>();
    private final Deque<Step> undo = new ArrayDeque<>();

    FolderUpdate(Path folder) {
        this.folder = folder;
    }

    /** @param path the place below the folder; what is there must be removed in the same update */
    void write(String path, byte[] content) {
        written.put(path, content);
    }

    /** @param fingerprint the content that the file must still have */
    void remove(String path, String fingerprint) {
        removed.put(path, fingerprint);
    }

    boolean removes(String path) {
        return removed.containsKey(path);
    }

    /** The files that go without a new one in their place. */
    List<String> getDeleted() {
        return removed.keySet().stream().filter(path -> !written.containsKey(path)).toList();
    }

    /** Links are refused, because they would lead the update to files outside the folder. */
    void requireNoLinks() throws IOException {
        for (String path : written.keySet()) {
            RealFolders.requireNoObstacle(folder, folder.resolve(path).getParent());
        }
    }

    void run() throws IOException {
        if (written.isEmpty() && removed.isEmpty()) {
            return;
        }
        Path work = folder.resolve(WORK_FOLDER + UUID.randomUUID());
        try {
            createFolder(work);
            List<Path> fresh = writeNewFiles(work);
            moveOldFilesAway(work);
            int number = 0;
            for (String path : written.keySet()) {
                place(fresh.get(number++), folder.resolve(path));
            }
        } catch (IOException | RuntimeException e) {
            takeBack(e, work);
            throw e;
        }
        cleanUp(work);
    }

    private List<Path> writeNewFiles(Path work) throws IOException {
        List<Path> fresh = new ArrayList<>();
        for (byte[] content : written.values()) {
            Path file = work.resolve("new" + fresh.size());
            undo.push(() -> Files.deleteIfExists(file));
            Files.write(file, content);
            fresh.add(file);
        }
        return fresh;
    }

    private void moveOldFilesAway(Path work) throws IOException {
        int number = 0;
        for (Map.Entry<String, String> old : removed.entrySet()) {
            Path file = folder.resolve(old.getKey());
            RealFolders.requireNoObstacle(folder, file.getParent());
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                    || !Fingerprint.of(file).equals(old.getValue())) {
                throw new IOException(file + " was changed during the export.");
            }
            Path safe = work.resolve("old" + number++);
            Files.move(file, safe);
            undo.push(() -> Files.move(safe, file));
        }
    }

    private void place(Path file, Path target) throws IOException {
        RealFolders.requireNoObstacle(folder, target.getParent());
        createFolder(target.getParent());
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException(target + " appeared during the export.");
        }
        Files.move(file, target);
        undo.push(() -> Files.delete(target));
    }

    private void createFolder(Path wanted) throws IOException {
        if (Files.isDirectory(wanted)) {
            return;
        }
        if (Files.exists(wanted, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException(wanted + " is a file, but the export needs a folder with this name.");
        }
        createFolder(wanted.toAbsolutePath().getParent());
        Files.createDirectory(wanted);
        undo.push(() -> Files.delete(wanted));
    }

    private void takeBack(Exception reason, Path work) throws IOException {
        boolean complete = true;
        for (Step step : undo) {
            try {
                step.run();
            } catch (IOException e) {
                reason.addSuppressed(e);
                complete = false;
            }
        }
        if (!complete) {
            throw new IOException(reason.getMessage() + "\nNot everything could be put back. The old files are in "
                    + keep(work) + ".", reason);
        }
    }

    /** With another name, the next update does not take the folder for a leftover. */
    private Path keep(Path work) {
        Path safe = folder.resolve("old-files-" + work.getFileName().toString().substring(WORK_FOLDER.length()));
        try {
            return Files.move(work, safe);
        } catch (IOException e) {
            return work;
        }
    }

    /** The export has worked. If something small cannot be tidied up, that is no reason to complain. */
    private void cleanUp(Path work) {
        try {
            for (int i = 0; i < removed.size(); i++) {
                Files.delete(work.resolve("old" + i));
            }
            Files.delete(work);
            for (String path : removed.keySet()) {
                deleteEmptyFolders(folder.resolve(path).getParent());
            }
            deleteLeftovers();
        } catch (IOException e) {
            // Intentionally ignored, see above.
        }
    }

    /** An update that was killed could not delete its work folder. */
    private void deleteLeftovers() throws IOException {
        for (Path place : list(folder)) {
            if (LEFTOVER.matcher(place.getFileName().toString()).matches() && RealFolders.isRealFolder(place)) {
                List<Path> files = list(place);
                if (files.stream().allMatch(FolderUpdate::isWorkFile)) {
                    for (Path file : files) {
                        Files.delete(file);
                    }
                    Files.delete(place);
                }
            }
        }
    }

    private static boolean isWorkFile(Path file) {
        return WORK_FILE.matcher(file.getFileName().toString()).matches()
                && Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS);
    }

    private static List<Path> list(Path place) throws IOException {
        try (Stream<Path> files = Files.list(place)) {
            return files.toList();
        }
    }

    private void deleteEmptyFolders(Path start) throws IOException {
        try {
            Path place = start;
            while (!place.equals(folder) && RealFolders.isRealFolder(place)) {
                Files.delete(place);
                place = place.getParent();
            }
        } catch (DirectoryNotEmptyException e) {
            // Other files are still in it.
        }
    }
}
