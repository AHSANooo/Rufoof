package ui.admin;

import javax.swing.*;
import java.awt.*;
import ui.common.Theme;
import models.MockData;

public class AdminHomePanel extends JPanel {

    public AdminHomePanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        statsPanel.setBackground(Theme.BG_COLOR);
        
        statsPanel.add(createStatCard("Total Users", String.valueOf(MockData.users.size()), Theme.PRIMARY_COLOR));
        statsPanel.add(createStatCard("Total Books", String.valueOf(MockData.books.size()), Theme.ACCENT_COLOR));
        statsPanel.add(createStatCard("Active Loans", String.valueOf(MockData.loans.size()), Theme.SUCCESS_COLOR));
        
        add(statsPanel, BorderLayout.NORTH);
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(200, 150));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.HEADER_FONT);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
}
