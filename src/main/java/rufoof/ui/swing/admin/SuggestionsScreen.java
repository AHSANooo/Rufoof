package rufoof.ui.swing.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import rufoof.ui.swing.common.UIUtils;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import rufoof.config.SpringContext;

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

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                try {
                    // Try to find a SuggestionRepository class and bean reflectively
                    Class<?> repoClass = Class.forName("rufoof.repositories.SuggestionRepository");
                    Object repoBean = SpringContext.getBean(repoClass);

                    Method findAll = repoClass.getMethod("findAll");
                    Object result = findAll.invoke(repoBean);

                    if (result instanceof Iterable) {
                        for (Object suggestion : (Iterable<?>) result) {
                            String userName = extractUserName(suggestion);
                            String text = extractSuggestionText(suggestion);
                            rows.add(new Object[]{userName, text});
                        }
                    }
                } catch (ClassNotFoundException cnf) {
                    // Repository class not present - fall through to empty list
                } catch (Exception e) {
                    // Any reflection/runtime errors -> return whatever we collected
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    if (rows == null || rows.isEmpty()) {
                        tableModel.addRow(new Object[]{"-", "No suggestions available"});
                    } else {
                        rows.forEach(r -> tableModel.addRow(r));
                    }
                } catch (Exception e) {
                    tableModel.addRow(new Object[]{"-", "Failed to load suggestions"});
                }
            }
        }.execute();
    }

    private String extractUserName(Object suggestion) {
        if (suggestion == null) return "Unknown";
        try {
            Method getUser = findMethod(suggestion.getClass(), "getUser");
            if (getUser != null) {
                Object user = getUser.invoke(suggestion);
                if (user != null) {
                    String[] candidateGetters = {"getName", "getFullName", "getUsername", "getEmail"};
                    for (String g : candidateGetters) {
                        Method m = findMethod(user.getClass(), g);
                        if (m != null) {
                            Object val = m.invoke(user);
                            if (val != null) return String.valueOf(val);
                        }
                    }
                    // Fallback to toString
                    return user.toString();
                }
            }
        } catch (Exception ignored) {}
        return "Unknown";
    }

    private String extractSuggestionText(Object suggestion) {
        if (suggestion == null) return "";
        try {
            String[] candidateGetters = {"getText", "getMessage", "getContent", "getSuggestion"};
            for (String g : candidateGetters) {
                Method m = findMethod(suggestion.getClass(), g);
                if (m != null) {
                    Object val = m.invoke(suggestion);
                    if (val != null) return String.valueOf(val);
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    private Method findMethod(Class<?> cls, String name) {
        try {
            return cls.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
