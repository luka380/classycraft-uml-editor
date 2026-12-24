package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import java.util.List;

/** Deletes the element that is clicked; if it is selected, everything selected goes with it. */
class DeleteState extends State {

    private final DiagramController controller;

    DeleteState(DiagramController controller) {
        this.controller = controller;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        editor.getScene().elementAt(input.point()).ifPresent(element -> controller.delete(editor.getDiagram(),
                editor.getSelection().contains(element)
                        ? List.copyOf(editor.getSelection().getElements()) : List.of(element)));
    }
}
