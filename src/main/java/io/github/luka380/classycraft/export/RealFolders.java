package io.github.luka380.classycraft.export;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Optional;

/** Tells real folders from links, which would lead an export to files somewhere else. */
final class RealFolders {

    private RealFolders() {
    }

    /** Whether this is a folder and neither a symbolic link nor a junction, the similar thing on Windows. */
    static boolean isRealFolder(Path path) {
        try {
            BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class,
                    LinkOption.NOFOLLOW_LINKS);
            return attributes.isDirectory() && !attributes.isOther();
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Finds the first thing on the way from the export folder to a place inside it that is no real
     * folder. The export folder itself can be a link, because the user has chosen it.
     */
    static Optional<Path> findObstacle(Path exportFolder, Path place) {
        Optional<Path> obstacle = Optional.empty();
        for (Path step = place; !step.equals(exportFolder); step = step.getParent()) {
            if (Files.exists(step, LinkOption.NOFOLLOW_LINKS) && !isRealFolder(step)) {
                obstacle = Optional.of(step);
            }
        }
        return obstacle;
    }

    /** @throws IOException if the way to the place does not only consist of real or missing folders */
    static void requireNoObstacle(Path exportFolder, Path place) throws IOException {
        Optional<Path> obstacle = findObstacle(exportFolder, place);
        if (obstacle.isPresent()) {
            throw new IOException(obstacle.get() + (Files.isRegularFile(obstacle.get(), LinkOption.NOFOLLOW_LINKS)
                    ? " is a file, but the export needs a folder with this name."
                    : " is a link. The export does not write to or delete from other folders."));
        }
    }
}
