package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.command.AddNodesCommand;
import io.github.luka380.classycraft.command.ChangeValueCommand;
import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.command.EditElementsCommand;
import io.github.luka380.classycraft.command.RemoveNodesCommand;
import io.github.luka380.classycraft.controller.Dialogs.DiagramDetails;
import io.github.luka380.classycraft.controller.Dialogs.ProjectDetails;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.factory.DiagramFactory;
import io.github.luka380.classycraft.repository.factory.NodeFactory;
import io.github.luka380.classycraft.repository.factory.PackageFactory;
import io.github.luka380.classycraft.repository.factory.ProjectFactory;
import io.github.luka380.classycraft.storage.Settings;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Everything that changes the project tree. */
public class ProjectController extends Controller {

    private final ProjectExplorer explorer;
    private final Dialogs dialogs;
    private final Settings settings;
    private final TemplateGallery gallery;

    public ProjectController(CommandManager commandManager, MessageGenerator messages, ProjectExplorer explorer,
                             Dialogs dialogs, Settings settings, TemplateGallery gallery) {
        super(commandManager, messages);
        this.explorer = explorer;
        this.dialogs = dialogs;
        this.settings = settings;
        this.gallery = gallery;
    }

    /** @return the new project, or empty if the user cancelled */
    public Optional<Project> newProject() {
        ProjectDetails suggestion = new ProjectDetails(explorer.findFreeName("Project1"), settings.getAuthor(),
                settings.getFolder());
        return dialogs.askForProject(suggestion, details -> {
            explorer.requireNameFree(Names.requireName(details.name()), null);
            Project.checkAuthor(details.author());
        }).flatMap(details -> {
            Optional<Project> project = add(new ProjectFactory(details.author(), details.folder()), explorer,
                    details.name()).map(Project.class::cast);
            project.ifPresent(p -> remember(p.getAuthor()));
            return project;
        });
    }

    private void remember(String author) {
        try {
            settings.setAuthor(author);
        } catch (IOException e) {
            report(SystemEvent.SETTINGS_FAILED, e.getMessage());
        }
    }

    public Optional<PackageNode> addPackage(ClassyNodeComposite parent) {
        NodeFactory factory = new PackageFactory();
        return dialogs.askForText("New package", "Name:", factory.suggestName(parent),
                        name -> parent.requireNameFree(Names.requireName(name), null))
                .flatMap(name -> add(factory, parent, name)).map(PackageNode.class::cast);
    }

    /** The user can start with an empty diagram or with a copy of a template. */
    public Optional<Diagram> addDiagram(PackageNode parent) {
        NodeFactory factory = new DiagramFactory();
        return dialogs.askForDiagram(factory.suggestName(parent), templates(),
                        details -> parent.requireNameFree(Names.requireName(details.name()), null))
                .flatMap(details -> addDiagram(factory, parent, details));
    }

    private Optional<Diagram> addDiagram(NodeFactory factory, PackageNode parent, DiagramDetails details) {
        if (details.template() == null) {
            return add(factory, parent, details.name()).map(Diagram.class::cast);
        }
        try {
            Diagram diagram = gallery.load(details.template());
            diagram.setName(details.name());
            boolean added = execute(() -> new AddNodesCommand("Add diagram " + diagram.getName(), parent,
                    List.of(diagram)));
            return added ? Optional.of(diagram) : Optional.empty();
        } catch (IOException e) {
            report(SystemEvent.TEMPLATE_FAILED, e.getMessage());
            return Optional.empty();
        }
    }

    private List<Template> templates() {
        try {
            return gallery.getTemplates();
        } catch (IOException e) {
            report(SystemEvent.TEMPLATE_FAILED, e.getMessage());
            return List.of();
        }
    }

    private Optional<ClassyNode> add(NodeFactory factory, ClassyNodeComposite parent, String name) {
        Optional<ClassyNode> node = attempt(() -> factory.createNode(name));
        return node.filter(n -> execute(() -> new AddNodesCommand("Add " + n.getKind() + " " + n.getName(),
                parent, List.of(n))));
    }

    public void rename(ClassyNode node) {
        if (node instanceof ProjectExplorer) {
            report(SystemEvent.NODE_CANNOT_BE_RENAMED, node.getKind());
            return;
        }
        dialogs.askForText("Rename " + node.getKind(), "New name:", node.getName(), node::requireFreeName)
                .ifPresent(name -> rename(node, name));
    }

    public void rename(ClassyNode node, String newName) {
        if (node instanceof ProjectExplorer) {
            report(SystemEvent.NODE_CANNOT_BE_RENAMED, node.getKind());
            return;
        }
        execute(() -> {
            String name = node.requireFreeName(newName);
            String description = "Rename " + node.getName();
            if (name.equals(node.getName())) {
                return null;
            }
            if (node instanceof Interclass box) {
                Interclass renamed = box.copy();
                renamed.setName(name);
                return new EditElementsCommand(description, box.getDiagram(), ClassRename.edits(box, renamed));
            }
            return new ChangeValueCommand<>(description, node, node::setName, node.getName(), name);
        });
    }

    public void editAuthor(Project project) {
        dialogs.askForText("Author of " + project.getName(), "Author:", project.getAuthor(), Project::checkAuthor)
                .ifPresent(author -> execute(() -> author.strip().equals(project.getAuthor()) ? null
                        : new ChangeValueCommand<>("Change author of " + project.getName(), project,
                                project::setAuthor, project.getAuthor(), author)));
    }

    /** The folder is a setting of this computer and not part of the project file, so there is no undo. */
    public void editFolder(Project project) {
        dialogs.chooseFolder("Folder for the files of " + project.getName(),
                project.getFolder().orElseGet(settings::getFolder)).ifPresent(project::setFolder);
    }

    public void editDescription(Diagram diagram) {
        dialogs.askForDescription("Description of " + diagram.getName(), diagram.getDescription(),
                        Names::requireDescription)
                .map(Names::requireDescription)
                .filter(text -> !text.equals(diagram.getDescription()))
                .ifPresent(text -> execute(() -> new ChangeValueCommand<>(
                        "Change description of " + diagram.getName(), diagram, diagram::setDescription,
                        diagram.getDescription(), text)));
    }

    /** Removes a node of any kind. The caller has already dealt with unsaved projects. */
    public void remove(ClassyNode node) {
        if (node instanceof ProjectExplorer) {
            report(SystemEvent.NODE_CANNOT_BE_DELETED, node.getKind());
            return;
        }
        String description = "Delete " + node.getKind() + " " + node.getDisplayName();
        execute(() -> node instanceof DiagramElement element
                ? RemoveNodesCommand.forElements(description, element.getDiagram(), Set.of(element))
                : new RemoveNodesCommand(description, node.getParent(), Set.of(node)));
    }
}
