package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Enum;

public class EnumMenu extends StateView<Enum>{

    protected EnumMenu(Enum obj) {
        super(obj);


    }

    @Override
    Enum getDefaultValue() {
        return null;
    }

    @Override
    Enum getCopy(Enum obj) {
        return null;
    }
}
