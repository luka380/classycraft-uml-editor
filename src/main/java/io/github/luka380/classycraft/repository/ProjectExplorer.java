package io.github.luka380.classycraft.repository;

import java.util.List;

/** The root of the tree. It holds the open projects and cannot be renamed or deleted. */
public class ProjectExplorer extends ClassyNodeComposite {

    public ProjectExplorer() {
        super("Project explorer");
    }

    @Override
    public String getKind() {
        return "project explorer";
    }

    @Override
    public boolean accepts(ClassyNode child) {
        return child instanceof Project;
    }

    public List<Project> getProjects() {
        return getChildren().stream().map(Project.class::cast).toList();
    }
}
