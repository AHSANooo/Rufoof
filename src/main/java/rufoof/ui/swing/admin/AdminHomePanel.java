package rufoof.ui.swing.admin;

import javax.swing.*;
import java.awt.*;
import rufoof.ui.swing.common.Theme;
import java.lang.reflect.Method;

import rufoof.config.SpringContext;
import rufoof.ui.swing.common.Theme;
import rufoof.repositories.UserRepository;
import rufoof.repositories.BookRepository;
import rufoof.repositories.LoanRepository;

public class AdminHomePanel extends JPanel {

    private final JLabel usersValueLabel = new JLabel("...");
    private final JLabel booksValueLabel = new JLabel("...");
    private final JLabel loansValueLabel = new JLabel("...");

    public AdminHomePanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
        loadStats();
    }

    private void initUI() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        statsPanel.setBackground(Theme.BG_COLOR);

        statsPanel.add(createStatCard("Total Users", usersValueLabel, Theme.PRIMARY_COLOR));
        statsPanel.add(createStatCard("Total Books", booksValueLabel, Theme.ACCENT_COLOR));
        statsPanel.add(createStatCard("Active Loans", loansValueLabel, Theme.SUCCESS_COLOR));

        add(statsPanel, BorderLayout.NORTH);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(200, 150));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.HEADER_FONT);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void loadStats() {
        new SwingWorker<Long[], Void>() {
            @Override
            protected Long[] doInBackground() {
                long usersCount = 0;
                long booksCount = 0;
                long activeLoansCount = 0;

                UserRepository userRepo = null;
                BookRepository bookRepo = null;
                LoanRepository loanRepo = null;

                try { userRepo = SpringContext.getBean(UserRepository.class); } catch (Exception ignored) {}
                try { bookRepo = SpringContext.getBean(BookRepository.class); } catch (Exception ignored) {}
                try { loanRepo = SpringContext.getBean(LoanRepository.class); } catch (Exception ignored) {}

                try {
                    if (userRepo != null) usersCount = userRepo.count();
                } catch (Exception ignored) {}

                try {
                    if (bookRepo != null) booksCount = bookRepo.count();
                } catch (Exception ignored) {}

                try {
                    if (loanRepo != null) {
                        // Prefer counting active (not returned) loans if repository provides such a method.
                        try {
                            Method m = loanRepo.getClass().getMethod("countByReturnedFalse");
                            Object res = m.invoke(loanRepo);
                            if (res instanceof Number) activeLoansCount = ((Number) res).longValue();
                        } catch (NoSuchMethodException ns) {
                            // fallback to total loan count
                            activeLoansCount = loanRepo.count();
                        }
                    }
                } catch (Exception ignored) {}

                return new Long[]{usersCount, booksCount, activeLoansCount};
            }

            @Override
            protected void done() {
                try {
                    Long[] res = get();
                    usersValueLabel.setText(String.valueOf(res[0]));
                    booksValueLabel.setText(String.valueOf(res[1]));
                    loansValueLabel.setText(String.valueOf(res[2]));
                } catch (Exception e) {
                    usersValueLabel.setText("N/A");
                    booksValueLabel.setText("N/A");
                    loansValueLabel.setText("N/A");
                }
            }
        }.execute();
    }
}
