package ClassyCrafT.gui.swing.model;

import lombok.Getter;

@Getter
public class CTreeNodeEvent {
    private final ChangeType changeType;
    private final Object Change;

    public CTreeNodeEvent(ChangeType changeType, Object change) {
        this.changeType = changeType;
        Change = change;
    }

    public enum ChangeType {
        NodeValueChanged,
        NodeChildRemoved,
        NodeChildAdded
    }
}
