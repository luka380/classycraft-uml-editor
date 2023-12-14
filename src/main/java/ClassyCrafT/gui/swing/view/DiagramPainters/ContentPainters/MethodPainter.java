package ClassyCrafT.gui.swing.view.DiagramPainters.ContentPainters;

import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.DiagramElements.ClassContent;
import ClassyCrafT.gui.swing.model.DiagramElements.Metod;

import java.awt.*;

public class MethodPainter extends ContentPainter {
    @Override
    public void paint(Graphics2D g, ClassContent element, Point p) {
        g.setPaint(Color.BLACK);
        Metod method = (Metod) element;
        int iconsize = 15;
        p.x = p.x + 10;

        g.drawImage(Utils.getAndScale("/images/m.png", iconsize, iconsize).getImage(), p.x, p.y, null);

        switch (method.getModifier()) {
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

        g.drawString(method.getMethodString(), p.x + 2 * iconsize, p.y + 15);
    }
}
