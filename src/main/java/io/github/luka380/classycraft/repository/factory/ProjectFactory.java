package io.github.luka380.classycraft.repository.factory;

import io.github.luka380.classycraft.repository.Project;
import java.nio.file.Path;

/** Makes projects. */
public class ProjectFactory extends NodeFactory {

    private final String author;
    private final Path folder;

    public ProjectFactory(String author, Path folder) {
        super("Project1");
        this.author = author;
        this.folder = folder;
    }

    @Override
    public Project createNode(String name) {
        Project project = new Project(name, author);
        project.setFolder(folder);
        return project;
    }
}
