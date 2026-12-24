package io.github.luka380.classycraft.command;

import io.github.luka380.classycraft.observer.Publisher;
import io.github.luka380.classycraft.repository.Project;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Executes commands and remembers them for undo and redo.
 *
 * <p>Publishes the command that was just executed, undone or redone, or an empty value when the
 * history was cleared.
 */
public class CommandManager extends Publisher<Optional<Command>> {

    static final int HISTORY_LENGTH = 500;

    /** A command with the state number of its project before and after it. */
    private record Entry(Command command, long stateBefore, long stateAfter) {
    }

    private final Deque<Entry> done = new ArrayDeque<>();
    private final Deque<Entry> undone = new ArrayDeque<>();
    private long lastState;

    /** If the command fails, nothing is remembered and the exception goes on to the caller. */
    public void execute(Command command) {
        long before = command.getProject().getState();
        command.execute();
        Entry entry = new Entry(command, before, ++lastState);
        done.push(entry);
        if (done.size() > HISTORY_LENGTH) {
            done.removeLast();
        }
        undone.clear();
        finish(entry, entry.stateAfter());
    }

    /** @return the command that was undone, or empty if there was none */
    public Optional<Command> undo() {
        if (!canUndo()) {
            return Optional.empty();
        }
        Entry entry = done.pop();
        entry.command().undo();
        undone.push(entry);
        finish(entry, entry.stateBefore());
        return Optional.of(entry.command());
    }

    /** @return the command that was executed again, or empty if there was none */
    public Optional<Command> redo() {
        if (!canRedo()) {
            return Optional.empty();
        }
        Entry entry = undone.pop();
        entry.command().execute();
        done.push(entry);
        finish(entry, entry.stateAfter());
        return Optional.of(entry.command());
    }

    private void finish(Entry entry, long state) {
        entry.command().getProject().setState(state);
        publish(Optional.of(entry.command()));
    }

    public boolean canUndo() {
        return !done.isEmpty();
    }

    public boolean canRedo() {
        return !undone.isEmpty();
    }

    /** The description of the command that undo would take back. */
    public Optional<String> getUndoDescription() {
        return Optional.ofNullable(done.peek()).map(e -> e.command().getDescription());
    }

    public Optional<String> getRedoDescription() {
        return Optional.ofNullable(undone.peek()).map(e -> e.command().getDescription());
    }

    /** The projects that undo or redo can still bring back or change. */
    public Set<Project> getProjects() {
        return Stream.concat(done.stream(), undone.stream()).map(e -> e.command().getProject())
                .collect(Collectors.toSet());
    }

    /** Forgets everything. Called when a project is opened, which cannot be undone. */
    public void clear() {
        done.clear();
        undone.clear();
        publish(Optional.empty());
    }
}
