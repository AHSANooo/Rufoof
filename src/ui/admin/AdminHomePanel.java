package ui.admin;

import javax.swing.*;
import java.awt.*;
import ui.common.Theme;
import models.MockData;

public class AdminHomePanel extends JPanel {

    public AdminHomePanel() {
        setLayout(new GridLayout(1, 3, 20, 20));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        add(createStatCard("Total Users", String.valueOf(MockData.users.size()), Theme.PRIMARY_COLOR));
        add(createStatCard("Total Books", String.valueOf(MockData.books.size()), Theme.ACCENT_COLOR));
        add(createStatCard("Active Loans", String.valueOf(MockData.loans.size()), Theme.SUCCESS_COLOR));
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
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
