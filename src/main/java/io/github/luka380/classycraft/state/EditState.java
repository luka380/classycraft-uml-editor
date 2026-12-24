package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import java.util.List;

/** Opens the editor of the element that is clicked. */
class EditState extends State {

    private final DiagramController controller;

    EditState(DiagramController controller) {
        this.controller = controller;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        editor.getScene().elementAt(input.point()).ifPresent(element -> {
            editor.getSelection().set(List.of(element));
            controller.edit(element);
        });
    }
}
