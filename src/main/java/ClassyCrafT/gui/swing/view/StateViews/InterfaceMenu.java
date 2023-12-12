package ClassyCrafT.gui.swing.view.StateViews;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.DiagramElements.Interfejs;

import java.awt.*;
import java.util.ArrayList;

public class InterfaceMenu extends StateView<Interfejs> {
    protected InterfaceMenu(Interfejs obj) {
        super(obj);


    }

    @Override
    Interfejs getDefaultValue() {
        return new Interfejs("NamePlaceholder", Color.BLACK, 5, "", null, new Dimension(0,0), new Point(0,0), AccessModifiers.DEFAULT, new ArrayList<>(), "");
    }

    @Override
    Interfejs getCopy(Interfejs obj) {
        return new Interfejs(obj);
    }
}
