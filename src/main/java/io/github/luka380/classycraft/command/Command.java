package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Project;

/** Command pattern: one change of the model that can be undone and done again. */
public interface Command {

    void execute();

    /** Puts the model back exactly as it was before {@link #execute()}. */
    void undo();

    /** Shown to the user, for example in "Undo: Add class Order". */
    String getDescription();

    /** The project whose file no longer matches after this command. */
    Project getProject();

    /** Where the change can be seen, so that undo and redo can bring it into view. */
    ClassyNode getPlace();
}
