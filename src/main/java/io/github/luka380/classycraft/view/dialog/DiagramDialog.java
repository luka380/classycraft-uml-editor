package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.controller.Dialogs.DiagramDetails;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.awt.Window;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Asks for the name of a new diagram and for a template to start from. */
class DiagramDialog extends FormDialog<DiagramDetails> {

    /** An entry of the list; the first one stands for no template. */
    private record Choice(String label, Template template) {

        @Override
        public String toString() {
            return label;
        }
    }

    private final JTextField name;
    private final JComboBox<Choice> template = named(new JComboBox<>(), "template");

    DiagramDialog(Window owner, String suggestedName, List<Template> templates, Consumer<DiagramDetails> check) {
        super(owner, "New diagram", check);
        name = named(new JTextField(suggestedName, 24), "name");
        name.selectAll();
        template.addItem(new Choice("Empty diagram", null));
        templates.forEach(t -> template.addItem(new Choice(t.toString(), t)));
    }

    Optional<DiagramDetails> ask() {
        return ask(new FormPanel().addRow("Name:", name).addRow("Start with:", template).fill());
    }

    @Override
    protected DiagramDetails read() {
        return new DiagramDetails(name.getText(), ((Choice) template.getSelectedItem()).template());
    }
}
