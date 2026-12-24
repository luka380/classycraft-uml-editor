package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Window;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

/** The template gallery with a preview of the selected template. */
class TemplateDialog extends FormDialog<Template> {

    private final TemplateGallery gallery;
    private final Consumer<Template> deleter;
    private final DefaultListModel<Template> model = new DefaultListModel<>();
    private final JList<Template> list = named(new JList<>(model), "templates");
    private final JButton delete = button("Delete", "delete-template", this::deleteSelected);
    private final Preview preview = new Preview();

    TemplateDialog(Window owner, TemplateGallery gallery, Consumer<Template> deleter) {
        super(owner, "Template gallery", t -> { });
        this.gallery = gallery;
        this.deleter = deleter;
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> showSelected());
        fillList();
    }

    private void fillList() {
        model.clear();
        try {
            model.addAll(gallery.getTemplates());
        } catch (IOException e) {
            preview.showProblem(e.getMessage());
        }
        list.setSelectedIndex(0);
        showSelected();
    }

    private void showSelected() {
        Template template = list.getSelectedValue();
        delete.setEnabled(template != null && !template.isBuiltIn());
        if (template == null) {
            return;
        }
        try {
            preview.showScene(new DiagramScene(gallery.load(template)));
        } catch (IOException e) {
            preview.showProblem(e.getMessage());
        }
    }

    private void deleteSelected() {
        deleter.accept(list.getSelectedValue());
        fillList();
    }

    Optional<Template> ask() {
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.add(new JScrollPane(list), BorderLayout.CENTER);
        left.add(delete, BorderLayout.SOUTH);
        left.setPreferredSize(new Dimension(200, 340));
        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(left, BorderLayout.WEST);
        content.add(preview, BorderLayout.CENTER);
        return ask(content);
    }

    @Override
    protected Template read() {
        if (list.getSelectedValue() == null) {
            throw new ValidationException("Select a template.");
        }
        return list.getSelectedValue();
    }

    /** Draws a small version of a diagram, or says why it cannot be shown. */
    private static final class Preview extends JPanel {

        private static final int MARGIN = 14;

        private DiagramScene scene;
        private final JTextArea problem = named(new JTextArea(), "template-problem");

        Preview() {
            super(new BorderLayout());
            setPreferredSize(new Dimension(480, 340));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            problem.setEditable(false);
            problem.setLineWrap(true);
            problem.setWrapStyleWord(true);
            problem.setMargin(new Insets(MARGIN, MARGIN, MARGIN, MARGIN));
            add(problem, BorderLayout.CENTER);
        }

        void showScene(DiagramScene newScene) {
            scene = newScene;
            problem.setVisible(false);
            repaint();
        }

        void showProblem(String text) {
            scene = null;
            problem.setText(text);
            problem.setVisible(true);
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (scene == null) {
                return;
            }
            Rectangle2D bounds = scene.getBounds();
            double scale = Math.min(1, Math.min((getWidth() - 2.0 * MARGIN) / Math.max(1, bounds.getWidth()),
                    (getHeight() - 2.0 * MARGIN) / Math.max(1, bounds.getHeight())));
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(getWidth() / 2.0, getHeight() / 2.0);
            g.scale(scale, scale);
            g.translate(-bounds.getCenterX(), -bounds.getCenterY());
            scene.paint(g);
            g.dispose();
        }
    }
}
