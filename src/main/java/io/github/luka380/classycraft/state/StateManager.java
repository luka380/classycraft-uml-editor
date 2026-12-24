package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.observer.Publisher;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.InterclassType;
import java.util.EnumMap;
import java.util.Map;

/** Knows the state of every tool and which one is current. Publishes the new tool. */
public class StateManager extends Publisher<Tool> {

    private final Map<Tool, State> states = new EnumMap<>(Tool.class);
    private Tool tool = Tool.SELECT;

    public StateManager(DiagramController controller, MessageGenerator messages) {
        states.put(Tool.SELECT, new SelectState(controller));
        states.put(Tool.MOVE, new MoveState(controller));
        states.put(Tool.EDIT, new EditState(controller));
        states.put(Tool.DUPLICATE, new DuplicateState(controller));
        states.put(Tool.DELETE, new DeleteState(controller));
        states.put(Tool.ZOOM, new ZoomState());
        states.put(Tool.CLASS, new AddInterclassState(controller, InterclassType.CLASS));
        states.put(Tool.INTERFACE, new AddInterclassState(controller, InterclassType.INTERFACE));
        states.put(Tool.ENUM, new AddInterclassState(controller, InterclassType.ENUM));
        for (ConnectionType type : ConnectionType.values()) {
            states.put(Tool.valueOf(type.name()), new AddConnectionState(controller, messages, type));
        }
    }

    public Tool getTool() {
        return tool;
    }

    public State getCurrentState() {
        return states.get(tool);
    }

    public void setTool(Tool newTool) {
        cancel();
        tool = newTool;
        publish(newTool);
    }

    /** Must be called before anything else changes the diagram, so that no drag is left half done. */
    public void cancel() {
        getCurrentState().cancel();
    }
}
