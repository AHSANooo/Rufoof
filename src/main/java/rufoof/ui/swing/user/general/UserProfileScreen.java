package rufoof.ui.swing.user.general;

import javax.swing.*;
import java.awt.*;

import rufoof.entities.User;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.StyledButton;
import java.util.Objects;

public class UserProfileScreen extends JPanel {
    private final User user;

    public UserProfileScreen(User user) {
        this.user = Objects.requireNonNull(user, "user must not be null");
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel nameLabel = new JLabel("Name: " + safe(user.getName()));
        nameLabel.setFont(Theme.HEADER_FONT);

        JLabel emailLabel = new JLabel("Email: " + safe(user.getEmail()));
        emailLabel.setFont(Theme.STANDARD_FONT);

        add(nameLabel);
        add(Box.createVerticalStrut(10));
        add(emailLabel);
        add(Box.createVerticalStrut(30));

        StyledButton suggestButton = new StyledButton("Suggest a Feature", Theme.ACCENT_COLOR);
        suggestButton.addActionListener(e -> showSuggestDialog());

        add(suggestButton);
    }

    private void showSuggestDialog() {
        String suggestion = JOptionPane.showInputDialog(this, "Enter your suggestion:");
        if (suggestion != null && !suggestion.trim().isEmpty()) {
            // Persisting suggestions should be handled by a service/repository.
            // For now log to console and show confirmation to keep UI coherent without using models.MockData.
            System.out.println("Suggestion from user " + safe(user.getEmail()) + ": " + suggestion.trim());
            JOptionPane.showMessageDialog(this, "Suggestion submitted! Thank you.");
        }
    }

    private String safe(String s) {
        return s != null ? s : "";
    }
}
