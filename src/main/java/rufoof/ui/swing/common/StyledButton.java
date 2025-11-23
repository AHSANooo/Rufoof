package rufoof.ui.swing.common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StyledButton extends JButton {

    public StyledButton(String text) {
        super(text);
        setupUI(Theme.PRIMARY_COLOR);
    }

    public StyledButton(String text, Color color) {
        super(text);
        setupUI(color);
    }

    private void setupUI(Color baseColor) {
        setFont(Theme.BUTTON_FONT);
        setForeground(Color.BLACK); // Better contrast on bright primary colors
        if (baseColor.equals(Theme.BG_COLOR) || baseColor.equals(Theme.CARD_BG)) {
            setForeground(Theme.TEXT_COLOR);
        }
        setBackground(baseColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false); // Important for custom painting
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Padding
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Hover Effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(baseColor.brighter());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(baseColor);
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.ROUNDING, Theme.ROUNDING);
        super.paintComponent(g);
        g2.dispose();
    }
}
