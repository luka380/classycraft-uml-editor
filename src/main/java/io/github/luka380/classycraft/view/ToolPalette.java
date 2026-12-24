package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.state.StateManager;
import io.github.luka380.classycraft.state.Tool;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.TransferHandler;

/** The toolbar with the tools for the diagram. Boxes can also be dragged from here to the diagram. */
class ToolPalette extends JToolBar {

    private static final int ICON_SIZE = 22;
    private static final int DRAG_DISTANCE = 8;

    private final Map<Tool, Action> actions = new EnumMap<>(Tool.class);

    ToolPalette(StateManager stateManager) {
        setFloatable(false);
        setName("palette");
        ButtonGroup group = new ButtonGroup();
        for (Tool tool : Tool.values()) {
            if (tool == Tool.CLASS || tool == Tool.AGGREGATION) {
                addSeparator();
            }
            Action action = createAction(tool, stateManager);
            actions.put(tool, action);
            JToggleButton button = new JToggleButton(action);
            button.setName("tool-" + tool.name().toLowerCase(Locale.ROOT));
            button.setHideActionText(true);
            button.setFocusable(false);
            if (isBox(tool)) {
                enableDrag(button, tool);
            }
            group.add(button);
            add(button);
        }
        showTool(stateManager.getTool());
        stateManager.addSubscriber(this::showTool);
    }

    private static Action createAction(Tool tool, StateManager stateManager) {
        Action action = new AbstractAction(tool.getLabel()) {
            @Override
            public void actionPerformed(ActionEvent event) {
                stateManager.setTool(tool);
            }
        };
        action.putValue(Action.SHORT_DESCRIPTION, tool.getLabel() + ": " + tool.getHint());
        action.putValue(Action.LARGE_ICON_KEY, Icons.valueOf(tool.name()).icon(ICON_SIZE));
        action.putValue(Action.SELECTED_KEY, false);
        return action;
    }

    Action getAction(Tool tool) {
        return actions.get(tool);
    }

    private void showTool(Tool tool) {
        actions.forEach((t, action) -> action.putValue(Action.SELECTED_KEY, t == tool));
    }

    static boolean isBox(Tool tool) {
        return tool == Tool.CLASS || tool == Tool.INTERFACE || tool == Tool.ENUM;
    }

    private static void enableDrag(JToggleButton button, Tool tool) {
        button.setTransferHandler(new TransferHandler() {
            @Override
            public int getSourceActions(JComponent component) {
                return COPY;
            }

            @Override
            protected Transferable createTransferable(JComponent component) {
                return new ToolTransfer(tool);
            }
        });
        MouseAdapter drag = new MouseAdapter() {
            private MouseEvent start;

            @Override
            public void mousePressed(MouseEvent event) {
                start = event;
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                start = null;
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (start != null && start.getPoint().distance(event.getPoint()) > DRAG_DISTANCE) {
                    button.getTransferHandler().exportAsDrag(button, start, TransferHandler.COPY);
                    button.getModel().setArmed(false);
                    button.getModel().setPressed(false);
                    start = null;
                }
            }
        };
        button.addMouseListener(drag);
        button.addMouseMotionListener(drag);
    }
}
