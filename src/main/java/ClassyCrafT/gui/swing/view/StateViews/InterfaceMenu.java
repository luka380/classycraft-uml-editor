package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;

public class InterfaceMenu extends StateView<Interfejs>{
    protected InterfaceMenu(Interfejs obj) {
        super(obj);


    }

    @Override
    Interfejs getDefaultValue() {
        return null;
    }

    @Override
    Interfejs getCopy(Interfejs obj) {
        return null;
    }
}
