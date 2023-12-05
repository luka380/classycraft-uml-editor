package ClassyCrafT.gui.swing.DiagramComponent.Painters.ContentPainters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.ClassContent;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enums.Atribut;
import ClassyCrafT.gui.swing.controller.Utils;

import java.awt.*;

public class AttributePainter extends ContentPainter {
    @Override
    public void paint(Graphics2D g, ClassContent element, Point p) {
        Atribut attribute = (Atribut) element;
        int iconsize = 15;
        p.x = p.x + 10;

        g.drawImage(Utils.getAndScale("/images/p.png", iconsize, iconsize).getImage(), p.x, p.y, null);

        switch (attribute.getModifier()) {
            case PUBLIC:
                g.drawImage(Utils.getAndScale("/images/public.png", iconsize, iconsize).getImage(), p.x + 15, p.y, null);
                break;
            case PRIVATE:
                g.drawImage(Utils.getAndScale("/images/private.png", iconsize, iconsize).getImage(), p.x + 15, p.y, null);
                break;
            case PROTECTED:
                g.drawImage(Utils.getAndScale("/images/key.png", iconsize, iconsize).getImage(), p.x + 15, p.y, null);
                break;
            case DEFAULT:
                break;
        }

        FontMetrics metrics = g.getFontMetrics();
        metrics.stringWidth(attribute.toString());

        g.drawString(attribute.toString(), p.x + 2 * iconsize, p.y + 15);
    }
}
