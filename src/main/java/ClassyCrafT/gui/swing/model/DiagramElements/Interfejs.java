package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Interfejs extends InterClass {

    private List<Metod> listOfMethods;

    public Interfejs(String name) {
        super(name);

        listOfMethods = new ArrayList<>();
    }

    public Interfejs(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<Metod> listOfMethods, String longestString) {
        super(name, paint, stroke, description, parent, size, position, visibility, longestString);
        this.listOfMethods = listOfMethods;
    }

    public Interfejs(Interfejs i) {
        super(i.getName(), i.getPaint(), i.getStroke(), "", null, new Dimension(i.getSize()), new Point(i.getPosition()), i.getVisibility(), i.longestString);
        listOfMethods = new ArrayList<>();
        for (Metod m : i.listOfMethods){
            listOfMethods.add(new Metod(m));
        }
    }

    public List<Metod> getListOfMethods(){
        return listOfMethods;
    }

    public void setListOfMethods(List<Metod> list){
        listOfMethods = list;
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }
}
