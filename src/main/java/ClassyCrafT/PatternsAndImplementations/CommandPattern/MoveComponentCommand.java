package ClassyCrafT.PatternsAndImplementations.CommandPattern;

import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Mappers;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.ProjectView;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MoveComponentCommand extends AbstractCommand {
    private final Point oldLocation;
    private final Point newLocation;
    private final List<InterClass> components;

    public MoveComponentCommand(DiagramView diagramView, Point oldLocation, Point newLocation, InterClass component) {
        super(diagramView);
        this.oldLocation = oldLocation;
        this.newLocation = newLocation;
        this.components = new ArrayList<>();
        this.components.add(component);
    }

    public MoveComponentCommand(DiagramView diagramView, Point oldLocation, Point newLocation, List<InterClass> components) {
        super(diagramView);
        this.oldLocation = oldLocation;
        this.newLocation = newLocation;
        this.components = new ArrayList<>();
        this.components.addAll(components);
    }

    @Override
    public void doCommand() {
        components.forEach(component->component.setPosition(newLocation));
        this.diagramView.selected.clear();
        this.diagramView.selected.addAll(components.stream().map(Mappers::getPainter).collect(Collectors.toList()));
        ProjectView.stateManager.setState(StateManager.States.MoveState);
    }

    @Override
    public void undoCommand() {
        components.forEach(component->component.setPosition(oldLocation));
        this.diagramView.selected.clear();
        this.diagramView.selected.addAll(components.stream().map(Mappers::getPainter).collect(Collectors.toList()));
//        ProjectView.stateManager.setState(StateManager.States.MoveState);
    }
}
