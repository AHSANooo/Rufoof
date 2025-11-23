package rufoof.ui.swing.common;

import javax.swing.*;
import java.awt.*;

public class HintPasswordField extends JPasswordField {
    private String hint;

    public HintPasswordField(String hint) {
        this.hint = hint;
        UIUtils.styleTextField(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getPassword().length == 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.setFont(getFont());
            int padding = 12; // Match UIUtils padding + border
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(hint, padding, y);
            g2.dispose();
        }
    }
}
