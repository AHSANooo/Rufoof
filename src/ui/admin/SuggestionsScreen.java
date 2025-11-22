package ui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import ui.common.Theme;
import ui.common.UIUtils;
import models.MockData;

public class SuggestionsScreen extends JPanel {
    private DefaultTableModel tableModel;

    public SuggestionsScreen() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        JLabel titleLabel = new JLabel("User Suggestions");
        titleLabel.setFont(Theme.HEADER_FONT);
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"User", "Suggestion"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        UIUtils.styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BG_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        loadSuggestions();
    }

    private void loadSuggestions() {
        tableModel.setRowCount(0);
        MockData.suggestions.forEach(s -> tableModel.addRow(new Object[]{s.getUser().getName(), s.getText()}));
    }
}
