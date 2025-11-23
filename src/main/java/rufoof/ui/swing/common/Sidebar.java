package rufoof.ui.swing.common;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Sidebar extends JPanel {
    private JPanel menuPanel;
    private List<StyledButton> menuButtons;
    private Runnable onLogout;

    public Sidebar(String title, Runnable onLogout) {
        this.onLogout = onLogout;
        this.menuButtons = new ArrayList<>();
        
        setLayout(new BorderLayout());
        setBackground(Theme.CARD_BG);
        setPreferredSize(new Dimension(250, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(50, 50, 50)));

        // Title Area
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.PRIMARY_COLOR);
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);

        // Menu Items
        menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        add(menuPanel, BorderLayout.CENTER);

        // Logout Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 20));
        bottomPanel.setOpaque(false);
        StyledButton logoutBtn = new StyledButton("Logout", Theme.ERROR_COLOR);
        logoutBtn.addActionListener(e -> {
            if (onLogout != null) onLogout.run();
        });
        bottomPanel.add(logoutBtn);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void addMenuButton(String text, Runnable action) {
        StyledButton btn = new StyledButton(text, Theme.CARD_BG);
        btn.setForeground(Theme.TEXT_COLOR);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(230, 45));
        
        btn.addActionListener(e -> {
            resetButtons();
            btn.setBackground(Theme.PRIMARY_COLOR);
            btn.setForeground(Color.BLACK);
            action.run();
        });

        menuButtons.add(btn);
        menuPanel.add(btn);
        menuPanel.add(Box.createVerticalStrut(10));
    }

    private void resetButtons() {
        for (StyledButton btn : menuButtons) {
            btn.setBackground(Theme.CARD_BG);
            btn.setForeground(Theme.TEXT_COLOR);
        }
    }
}
