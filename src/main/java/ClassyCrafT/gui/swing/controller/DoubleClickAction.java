package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.Project_Explorer.CTreeItem;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class DoubleClickAction extends MouseAdapter {

    public Consumer<MouseEvent> consumer;

    public DoubleClickAction(Consumer<MouseEvent> consumer) {
        this.consumer = consumer;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            consumer.accept(e);
        }
    }
}
