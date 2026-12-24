package io.github.luka380.classycraft.message;

/** Everything that can happen in the application and is worth a message. */
public enum SystemEvent {
    ACTION_NOT_ALLOWED(MessageType.ERROR, "%s"),
    NODE_CANNOT_BE_DELETED(MessageType.ERROR, "The %s cannot be deleted."),
    NODE_CANNOT_BE_RENAMED(MessageType.ERROR, "The %s cannot be renamed."),
    PACKAGE_HAS_NO_DIAGRAMS(MessageType.NOTIFICATION, "The package %s has no diagrams yet."),
    PROJECT_SAVED(MessageType.NOTIFICATION, "Project %s saved to %s."),
    PROJECT_NOT_SAVED(MessageType.ERROR, "The project could not be saved. The old file was not changed.\n\n%s"),
    PROJECT_OPENED(MessageType.NOTIFICATION, "Project %s opened."),
    PROJECT_NOT_CHANGED(MessageType.NOTIFICATION, "Project %s has no changes to save."),
    FILE_ALREADY_OPEN(MessageType.NOTIFICATION, "Project %s is already open."),
    OPEN_FILE_CHANGED(MessageType.WARNING, "Project %s is already open, but another program has changed its file. "
            + "To see the new content, remove the project from the tree and open the file again."),
    NAME_ALREADY_OPEN(MessageType.WARNING, "A project named %s is already open. Close or rename it first."),
    FILE_NOT_OPENED(MessageType.ERROR, "%s could not be opened. The open projects were not changed.\n\n%s"),
    TEMPLATE_SAVED(MessageType.NOTIFICATION, "Template %s saved."),
    TEMPLATE_LOADED(MessageType.NOTIFICATION, "Template %s added to the diagram."),
    TEMPLATE_DELETED(MessageType.NOTIFICATION, "Template %s deleted."),
    TEMPLATE_FAILED(MessageType.ERROR, "The template gallery reported a problem.\n\n%s"),
    IMAGE_EXPORTED(MessageType.NOTIFICATION, "Picture saved to %s."),
    IMAGE_NOT_EXPORTED(MessageType.ERROR, "The picture could not be saved.\n\n%s"),
    CODE_EXPORTED(MessageType.NOTIFICATION, "%d Java files written to %s."),
    CODE_NOT_EXPORTED(MessageType.ERROR, "The Java code could not be written.\n\n%s"),
    DIAGRAM_HAS_PROBLEMS(MessageType.ERROR, "This project would not compile as Java. Nothing was written.\n\n%s"),
    DIAGRAM_IS_EMPTY(MessageType.WARNING, "The diagram is empty, so there is nothing to export or print."),
    DIAGRAM_PRINTED(MessageType.NOTIFICATION, "Diagram %s sent to the printer."),
    NO_PRINTER(MessageType.ERROR, "No printer is installed on this computer."),
    PRINTING_FAILED(MessageType.ERROR, "The diagram could not be printed.\n\n%s"),
    SETTINGS_FAILED(MessageType.WARNING, "The settings could not be read or saved.\n\n%s"),
    COMMAND_UNDONE(MessageType.NOTIFICATION, "Undone: %s"),
    COMMAND_REDONE(MessageType.NOTIFICATION, "Redone: %s"),
    APPLICATION_STARTED(MessageType.NOTIFICATION, "Ready."),
    APPLICATION_CLOSED(MessageType.NOTIFICATION, "ClassyCraft closed."),
    UNEXPECTED_ERROR(MessageType.ERROR, "Something went wrong inside ClassyCraft. This is a mistake in the program.\n"
            + "Save your work and start it again.\n\n%s");

    private final MessageType type;
    private final String text;

    SystemEvent(MessageType type, String text) {
        this.type = type;
        this.text = text;
    }

    MessageType getType() {
        return type;
    }

    String format(Object... details) {
        return String.format(text, details);
    }
}
