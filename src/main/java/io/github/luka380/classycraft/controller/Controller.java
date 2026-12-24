package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.command.Command;
import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.Optional;
import java.util.function.Supplier;

/** What the controllers share: they turn wishes of the user into commands. */
abstract class Controller {

    private final CommandManager commandManager;
    private final MessageGenerator messages;

    Controller(CommandManager commandManager, MessageGenerator messages) {
        this.commandManager = commandManager;
        this.messages = messages;
    }

    /**
     * Makes and executes a command. If the model does not allow it, the user gets the reason.
     *
     * @param command may return {@code null} when there is nothing to do
     * @return whether the model was changed
     */
    boolean execute(Supplier<Command> command) {
        return attempt(() -> {
            Command made = command.get();
            if (made != null) {
                commandManager.execute(made);
            }
            return made;
        }).isPresent();
    }

    <T> Optional<T> attempt(Supplier<T> action) {
        try {
            return Optional.ofNullable(action.get());
        } catch (ValidationException e) {
            messages.generate(SystemEvent.ACTION_NOT_ALLOWED, e.getMessage());
            return Optional.empty();
        }
    }

    void report(SystemEvent event, Object... details) {
        messages.generate(event, details);
    }

    CommandManager getCommandManager() {
        return commandManager;
    }
}
