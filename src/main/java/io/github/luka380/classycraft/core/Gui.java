package io.github.luka380.classycraft.core;

import java.nio.file.Path;
import java.util.Optional;

/** A user interface for the application. */
public interface Gui {

    /** @param project a project file to open at once */
    void start(Optional<Path> project);
}
