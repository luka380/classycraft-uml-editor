package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * This class represents a command for moving a component in a diagram.
 * Does not check for collision!
 * Collision checking must be done pre move command
 */
public class MoveComponentCommand extends AbstractCommand {
    private final List<Point> oldLocation;
    private final Dimension distance;
    private final List<InterClass> components;

    public MoveComponentCommand(DiagramView diagramView, Point oldLocation, Dimension distanceToMove, InterClass component) {
        super(diagramView);
        this.oldLocation = new ArrayList<>();
        this.components = new ArrayList<>();
        this.oldLocation.add(oldLocation);
        this.components.add(component);
        this.distance = distanceToMove;
    }

    public MoveComponentCommand(DiagramView diagramView, List<Pair<Point, InterClassPainter>> startsAndComponents, Dimension distanceToMove) {
        super(diagramView);
        this.oldLocation = startsAndComponents.stream().map(Pair::getLeft).collect(Collectors.toList());
        this.components = startsAndComponents.stream().map(r -> (InterClass) Mappers.getElement(r.getRight())).collect(Collectors.toList());
        this.distance = distanceToMove;
    }

    @Override
    public void doCommand() {
        IntStream.range(0, components.size()).forEach(i -> {
            Point p = oldLocation.get(i);
            components.get(i).setPosition(new Point(p.x + distance.width, p.y + distance.height));
        });
        this.diagramView.selected.clear();
    }

    @Override
    public void undoCommand() {
        IntStream.range(0, components.size()).forEach(i -> components.get(i).setPosition(oldLocation.get(i)));
        this.diagramView.selected.clear();
    }
}
