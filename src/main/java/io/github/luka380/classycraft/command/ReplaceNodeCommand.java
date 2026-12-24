package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;

/** Puts another node in the place of one. Used when a connection becomes one of another type. */
public class ReplaceNodeCommand extends AbstractCommand {

    private final ClassyNodeComposite parent;
    private final ClassyNode original;
    private final ClassyNode replacement;
    private final int index;

    public ReplaceNodeCommand(String description, ClassyNode original, ClassyNode replacement) {
        super(description, original.getProject().orElseThrow(), original.getParent());
        this.parent = original.getParent();
        this.original = original;
        this.replacement = replacement;
        this.index = parent.getChildren().indexOf(original);
    }

    @Override
    public void execute() {
        swap(original, replacement);
    }

    @Override
    public void undo() {
        swap(replacement, original);
    }

    private void swap(ClassyNode out, ClassyNode in) {
        parent.removeChild(out);
        parent.addChild(in, index);
    }
}
