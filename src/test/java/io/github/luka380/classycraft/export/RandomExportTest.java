package io.github.luka380.classycraft.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.RandomModels;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Whatever is drawn: the export either names the problem or writes code that compiles. */
class RandomExportTest {

    private static final int PROJECTS = Integer.getInteger("classycraft.randomProjects", 600);

    @TempDir
    private Path folder;

    @Test
    void everyExportedProjectCompiles() throws Exception {
        int classes = 0;
        for (int seed = 0; seed < PROJECTS; seed++) {
            int number = seed;
            Project project = new RandomModels(seed).project();
            removeProblems(project);
            Path target = folder.resolve("p" + seed);
            JavaExporter.Plan plan = new JavaExporter().prepare(project, target);
            plan.run();
            classes += plan.getCount();
            Path sources = JavaExporter.folderFor(project, target);
            if (Files.exists(sources)) {
                String errors = Compiler.compile(sources, folder.resolve("c" + seed));
                assertEquals("", errors, () -> "seed " + number + "\n" + readAll(sources));
            }
        }
        assertTrue(classes > PROJECTS * 3, "Only " + classes + " classes were compiled");
    }

    /** Removes the classes that the exporter complains about until it accepts the project. */
    private static void removeProblems(Project project) {
        while (true) {
            try {
                new JavaCodeGenerator().generate(project);
                return;
            } catch (CodeProblemsException e) {
                String problem = e.getProblems().getFirst();
                Interclass culprit = project.stream().filter(Interclass.class::isInstance)
                        .map(Interclass.class::cast)
                        .filter(i -> problem.startsWith(i.getName() + " (diagram " + i.getDiagram().getName() + "):"))
                        .findFirst().orElseThrow(() -> new AssertionError("No class is named in: " + problem));
                Diagram diagram = culprit.getDiagram();
                diagram.getConnectionsOf(List.of(culprit)).forEach(diagram::removeChild);
                diagram.removeChild(culprit);
            }
        }
    }

    private static String readAll(Path sources) {
        try (var files = Files.walk(sources)) {
            StringBuilder all = new StringBuilder();
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                all.append("=== ").append(sources.relativize(file)).append('\n').append(Files.readString(file));
            }
            return all.toString();
        } catch (IOException e) {
            return e.toString();
        }
    }
}
