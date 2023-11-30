package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import java.util.ArrayList;
import java.util.List;

public class Interfejs extends InterClass {

    private List<Metod> listOfMethods;

    public Interfejs(String name) {
        super(name);

        listOfMethods = new ArrayList<>();
    }

    @Override
    public InterClass build() {
        return null;
    }
}
