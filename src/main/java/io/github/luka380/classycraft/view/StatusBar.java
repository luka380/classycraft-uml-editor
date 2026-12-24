package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.controller.EditorContext;
import io.github.luka380.classycraft.message.Message;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** The line at the bottom: the last notification on the left, the open diagram on the right. */
class StatusBar extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final JLabel message = new JLabel(" ");
    private final JLabel details = new JLabel();

    StatusBar(EditorContext context) {
        super(new BorderLayout(20, 0));
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        message.setName("status-message");
        details.setName("status-details");
        add(message, BorderLayout.CENTER);
        add(details, BorderLayout.EAST);
        context.addSubscriber(c -> details.setText(c.getEditor().map(StatusBar::describe).orElse("")));
    }

    void show(Message newMessage) {
        message.setText(PlainText.of(newMessage.time().format(TIME) + "  " + newMessage.text().replace('\n', ' ')));
    }

    private static String describe(DiagramEditor editor) {
        int selected = editor.getSelection().getElements().size();
        return (selected == 0 ? "" : selected + " selected   ") + Math.round(editor.getZoom() * 100) + " %";
    }
}
