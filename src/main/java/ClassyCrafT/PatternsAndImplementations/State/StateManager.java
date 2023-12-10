package ClassyCrafT.PatternsAndImplementations.State;

import ClassyCrafT.PatternsAndImplementations.State.States.*;
import lombok.Getter;
import lombok.Setter;

public class StateManager {

    private final AddClassState addClassState;
    private final AddConnectionState addConnectionState;
    private final AddContentState addContentState;
    private final DeleteState deleteState;
    private final SelectionState selectionState;
    private final NeutralState neutralState;
    private final EditState editState;

    @Getter
    @Setter
    protected State currentState;

    public StateManager() {
        addClassState = new AddClassState();
        addConnectionState = new AddConnectionState();
        addContentState = new AddContentState();
        deleteState = new DeleteState();
        selectionState = new SelectionState();
        neutralState = new NeutralState();
        editState = new EditState();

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
            case ContentState:
                currentState = addContentState;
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
            case Neutral:
                currentState = neutralState;
                break;
        }
    }

    public enum States {
        ClassState,
        ConnectionState,
        ContentState,
        DeleteState,
        SelectionState,
        EditState,
        Neutral
    }

}
