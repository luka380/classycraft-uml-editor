package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.ComponentFactory;
import ClassyCrafT.PatternsAndImplementations.CommandPattern.AddComponentCommand;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class AddConnectionState implements State {

    private InterClass from;
    private InterClass to;

    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        from = null;
        to = null;
        diagramView.elementAt(e.getPoint()).
                ifPresent(a -> from = (InterClass) ((AbstractElementPainter) a).diagramElement);
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        drawLine(diagramView, e.getPoint());
        diagramView.elementAt(e.getPoint()).ifPresent(a -> to = (InterClass) ((AbstractElementPainter) a).diagramElement);
        diagramView.temporaryPainter.setObject(null);

        if (from == null || to == null) {
            Utils.publishActionImpossible("Components are not selected");
            return;
        }

        ComponentFactory componentFactory = new ComponentFactory();
        Connection connection = (Connection) componentFactory.createConnection(from, to);
        if (connection == null)
            return;

        if (ApplicationFramework.treeModel.getObject().search(p -> p.getName().equals(connection.getName()) ? p : null) != null) {
            Utils.publishNameAlreadyUsed();
            return;
        }

        AddComponentCommand addComponentCommand = new AddComponentCommand(diagramView, connection);
        diagramView.commandManager.addCommand(addComponentCommand);
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
        drawLine(diagramView, e.getPoint());
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }

    private void drawLine(DiagramView diagramView, Point e) {
        if (from != null) {
            Point point = new Point(from.getPosition().x + from.getSize().width / 2, from.getPosition().y + from.getSize().height / 2);
            diagramView.temporaryPainter.setObject(new TemporaryPainter(g -> g.drawLine(point.x, point.y, e.x, e.y)));
        }
    }
}
