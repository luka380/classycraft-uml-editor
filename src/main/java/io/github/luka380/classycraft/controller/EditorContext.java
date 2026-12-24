package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.observer.Publisher;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import java.util.Optional;

/** What the user is looking at: the selected tree node, the open package and the visible diagram. */
public class EditorContext extends Publisher<EditorContext> {

    private ClassyNode selectedNode;
    private ClassyNodeComposite openNode;
    private DiagramEditor editor;

    public Optional<ClassyNode> getSelectedNode() {
        return Optional.ofNullable(selectedNode);
    }

    public void setSelectedNode(ClassyNode node) {
        selectedNode = node;
        publish(this);
    }

    /** The project or package shown on the right. */
    public Optional<ClassyNodeComposite> getOpenNode() {
        return Optional.ofNullable(openNode);
    }

    public void setOpenNode(ClassyNodeComposite node) {
        openNode = node;
        publish(this);
    }

    public Optional<DiagramEditor> getEditor() {
        return Optional.ofNullable(editor);
    }

    public void setEditor(DiagramEditor editor) {
        this.editor = editor;
        publish(this);
    }

    public Optional<Diagram> getDiagram() {
        return getEditor().map(DiagramEditor::getDiagram);
    }

    /** The project of the selected node; without one, the project that is open on the right. */
    public Optional<Project> getProject() {
        return getSelectedNode().flatMap(ClassyNode::getProject)
                .or(() -> getOpenNode().flatMap(ClassyNode::getProject));
    }
}
