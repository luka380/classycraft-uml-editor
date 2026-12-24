package io.github.luka380.classycraft.action;

import java.awt.event.ActionEvent;
import java.util.function.BooleanSupplier;
import javax.swing.AbstractAction;

/** One entry of the menus and toolbars. */
public class ClassyAction extends AbstractAction {

    private static final int SMALL = 18;
    private static final int LARGE = 22;

    private final BooleanSupplier available;
    private final Runnable work;

    ClassyAction(ActionId id, BooleanSupplier available, Runnable work) {
        super(id.getLabel());
        this.available = available;
        this.work = work;
        putValue(SHORT_DESCRIPTION, id.getHint());
        putValue(ACCELERATOR_KEY, id.getKeyStroke());
        putValue(ACTION_COMMAND_KEY, id.name());
        if (id.getIcon() != null) {
            putValue(SMALL_ICON, id.getIcon().icon(SMALL));
            putValue(LARGE_ICON_KEY, id.getIcon().icon(LARGE));
        }
    }

    void refresh() {
        setEnabled(available.getAsBoolean());
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        work.run();
    }
}
