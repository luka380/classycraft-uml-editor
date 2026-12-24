package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import java.util.List;

/** Duplicates the box that is clicked; if it is selected, everything selected is duplicated. */
class DuplicateState extends State {

    private final DiagramController controller;

    DuplicateState(DiagramController controller) {
        this.controller = controller;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        editor.getScene().interclassAt(input.point()).ifPresent(box -> {
            List<DiagramElement> originals = editor.getSelection().contains(box)
                    ? List.copyOf(editor.getSelection().getElements()) : List.of(box);
            editor.getSelection().set(controller.duplicate(editor.getDiagram(), originals));
        });
    }
}
