package ClassyCrafT.gui.swing.view;

import ClassyCrafT.AppCore;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class MyMenyBar extends JMenuBar {

    public MyMenyBar() {
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(AppCore.actionManager.getAction(ActionManager.ActionType.ExitAction));
        add(fileMenu);

        JMenu info = new JMenu("Info");
        info.setMnemonic(KeyEvent.VK_F);
        info.add(AppCore.actionManager.getAction(ActionManager.ActionType.AboutAction));
        info.add(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ObjectMapper mapper = new ObjectMapper();
                try {
                    Klasa k = (Klasa) ApplicationFramework.treeModel.getObject().search(p -> p instanceof Klasa ? p : null);
                    String json = mapper.writeValueAsString(k);
                    System.out.println(json);
                } catch (JsonProcessingException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
        add(info);
    }
}
