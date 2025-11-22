package ui.user.general;

import javax.swing.*;
import java.awt.*;
import ui.common.Theme;
import models.User;

public class UserProfileScreen extends JPanel {
    private User user;

    public UserProfileScreen(User user) {
        this.user = user;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel nameLabel = new JLabel("Name: " + user.getName());
        nameLabel.setFont(Theme.HEADER_FONT);
        
        JLabel emailLabel = new JLabel("Email: " + user.getEmail());
        emailLabel.setFont(Theme.STANDARD_FONT);
        
        add(nameLabel);
        add(Box.createVerticalStrut(10));
        add(emailLabel);
        add(Box.createVerticalStrut(30));

        JButton suggestButton = new JButton("Suggest a Feature");
        suggestButton.setBackground(Theme.ACCENT_COLOR);
        suggestButton.setForeground(Color.WHITE);
        suggestButton.addActionListener(e -> showSuggestDialog());
        
        add(suggestButton);
    }

    private void showSuggestDialog() {
        String suggestion = JOptionPane.showInputDialog(this, "Enter your suggestion:");
        if (suggestion != null && !suggestion.trim().isEmpty()) {
            models.MockData.suggestions.add(new models.Suggestion(suggestion, user));
            JOptionPane.showMessageDialog(this, "Suggestion submitted!");
        }
    }
}
