package ClassyCrafT.gui.swing.view;

import ClassyCrafT.core.Gui;
import ClassyCrafT.gui.swing.controller.Utils;

import javax.swing.*;
import java.awt.*;

public class AboutUsView extends JFrame implements Gui {

    public AboutUsView() {
    }

    @Override
    public void start() {
        this.setPreferredSize(new Dimension(400, 400));
        this.setMinimumSize(new Dimension(400, 400));
        GridBagLayout gbl = new GridBagLayout();
        this.setLayout(gbl);

        ImageIcon image1 = Utils.getAndScale("/images/Luka.jpeg", 200, 200);
        ImageIcon image2 = Utils.getAndScale("/images/Marija.jpeg", 200, 200);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridheight = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;

        JTextArea text = new JTextArea();
        text.setText("Luka Savic");
        text.setEditable(false);
        text.setLineWrap(true);
        text.setAlignmentY(Component.CENTER_ALIGNMENT);
        JPanel panel = new JPanel();
        panel.add(text);

        this.add(panel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridheight = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;

        JTextArea text1 = new JTextArea();
        text1.setText("Marija Simic");
        text1.setEditable(false);
        text1.setLineWrap(true);
        text1.setAlignmentY(Component.CENTER_ALIGNMENT);
        JPanel panel0 = new JPanel();
        panel0.add(text1);

        this.add(panel0, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridheight = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;

        JPanel panel1 = new JPanel();
        panel1.add(new JLabel(image1));

        this.add(panel1, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridheight = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;

        JPanel panel2 = new JPanel();
        panel2.add(new JLabel(image2));

        this.add(panel2, gbc);
        this.setVisible(true);
    }
}
