package io.github.luka380.classycraft.storage;

import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/** The whole content of a model as text, to compare two moments. */
public final class Snapshot {

    private Snapshot() {
    }

    /** Fails if the project could not be opened again, for example if a connection ends at nothing. */
    public static String of(Project project) {
        try {
            return new String(new Serializer().toBytes(project), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Includes whether each project differs from its file. */
    public static String of(ProjectExplorer explorer) {
        return explorer.getProjects().stream().map(p -> p.isChanged() + "\n" + of(p)).collect(Collectors.joining("\n"));
    }
}
