package rufoof.ui.swing.common;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIUtils {

    public static void styleTable(JTable table) {
        table.setBackground(Theme.CARD_BG);
        table.setForeground(Theme.TEXT_COLOR);
        table.setGridColor(new Color(80, 80, 80));
        table.setSelectionBackground(Theme.PRIMARY_COLOR);
        table.setSelectionForeground(Color.BLACK);
        table.setFont(Theme.STANDARD_FONT);
        table.setRowHeight(30);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.BG_COLOR);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setFont(Theme.HEADER_FONT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.PRIMARY_COLOR));
        
        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
    }

    public static void styleTextField(JTextField field) {
        field.setBackground(Theme.CARD_BG);
        field.setForeground(Theme.TEXT_COLOR);
        field.setCaretColor(Theme.TEXT_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.PRIMARY_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }
}
