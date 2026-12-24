package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Project;

/** Holds what every command has in common. */
abstract class AbstractCommand implements Command {

    private final String description;
    private final Project project;
    private final ClassyNode place;

    AbstractCommand(String description, Project project, ClassyNode place) {
        this.description = description;
        this.project = project;
        this.place = place;
    }

    @Override
    public final String getDescription() {
        return description;
    }

    @Override
    public final Project getProject() {
        return project;
    }

    @Override
    public final ClassyNode getPlace() {
        return place;
    }
}
