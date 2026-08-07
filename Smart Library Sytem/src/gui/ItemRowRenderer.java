package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Advanced GUI technique: custom renderer for table rows. Borrowed items are
 * shaded so librarians can spot availability at a glance without reading every cell.
 */
public class ItemRowRenderer extends DefaultTableCellRenderer {

    private static final Color BORROWED_BG = new Color(255, 235, 205);
    private static final Color AVAILABLE_BG = Color.WHITE;
    private static final Color SELECTED_BG = new Color(184, 207, 229);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String status = String.valueOf(table.getValueAt(row, 5));
        if (isSelected) {
            c.setBackground(SELECTED_BG);
        } else if ("Borrowed".equals(status)) {
            c.setBackground(BORROWED_BG);
        } else {
            c.setBackground(AVAILABLE_BG);
        }
        setHorizontalAlignment(column == 3 || column == 6 ? SwingConstants.CENTER : SwingConstants.LEFT);
        return c;
    }
}
