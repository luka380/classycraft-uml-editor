package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Position;
import java.util.List;

/** Adds a class, interface or enum where the user clicks. */
class AddInterclassState extends State {

    private final DiagramController controller;
    private final InterclassType type;

    AddInterclassState(DiagramController controller, InterclassType type) {
        this.controller = controller;
        this.type = type;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        Position position = new Position((int) input.point().getX(), (int) input.point().getY());
        controller.insert(editor.getDiagram(), type, position)
                .ifPresent(box -> editor.getSelection().set(List.of(box)));
    }
}
