package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.repository.ClassyNode;
import java.util.function.Consumer;

/** Changes one value of a node, such as its name, its author or its description. */
public class ChangeValueCommand<T> extends AbstractCommand {

    private final Consumer<T> setter;
    private final T before;
    private final T after;

    public ChangeValueCommand(String description, ClassyNode node, Consumer<T> setter, T before, T after) {
        super(description, node.getProject().orElseThrow(), node);
        this.setter = setter;
        this.before = before;
        this.after = after;
    }

    @Override
    public void execute() {
        setter.accept(after);
    }

    @Override
    public void undo() {
        setter.accept(before);
    }
}
