package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.ElementStyle;
import java.awt.Window;
import java.util.Optional;

/** Asks for the look of one or more elements. */
class StyleDialog extends FormDialog<ElementStyle> {

    private final StylePanel style;

    StyleDialog(Window owner, ElementStyle old) {
        super(owner, "Colours and font", s -> { });
        style = new StylePanel(old, true);
    }

    Optional<ElementStyle> ask() {
        return ask(style.fill());
    }

    @Override
    protected ElementStyle read() {
        return style.read();
    }
}
