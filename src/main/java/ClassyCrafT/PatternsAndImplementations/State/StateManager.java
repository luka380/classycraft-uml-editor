package ClassyCrafT.PatternsAndImplementations.State;

import ClassyCrafT.PatternsAndImplementations.State.States.*;
import ClassyCrafT.gui.swing.view.DiagramView;
import lombok.Getter;
import lombok.Setter;

public class StateManager {

    private final AddClassState addClassState;
    private final AddConnectionState addConnectionState;
    private final DeleteState deleteState;
    private final SelectionState selectionState;
    private final NeutralState neutralState;
    private final EditState editState;
    private final ZoomState zoomState;
    private final DuplicationState duplicationState;
    private final MoveState moveState;

    @Getter
    @Setter
    protected State currentState;

    public StateManager() {
        addClassState = new AddClassState();
        addConnectionState = new AddConnectionState();
        deleteState = new DeleteState();
        selectionState = new SelectionState();
        neutralState = new NeutralState();
        editState = new EditState();
        zoomState = new ZoomState();
        duplicationState = new DuplicationState();
        moveState = new MoveState();

        currentState = neutralState;
    }

    public void setState(StateManager.States state) {
        switch (state) {
            case ClassState:
                currentState = addClassState;
                break;
            case ConnectionState:
                currentState = addConnectionState;
                break;
            case DeleteState:
                currentState = deleteState;
                break;
            case SelectionState:
                currentState = selectionState;
                break;
            case EditState:
                currentState = editState;
                break;
            case DuplicateState:
                currentState = duplicationState;
                break;
            case ZoomState:
                currentState = zoomState;
                break;
            case MoveState:
                currentState = moveState;
                break;
            case Neutral:
                currentState = neutralState;
                break;
        }
    }

    public void internalChange(States type, DiagramView diagramView)
    {
        setState(type);
        currentState.stateChanged(diagramView);
    }

    public enum States {
        ClassState,
        ConnectionState,
        DeleteState,
        SelectionState,
        EditState,
        DuplicateState,
        ZoomState,
        MoveState,
        Neutral
    }

}
