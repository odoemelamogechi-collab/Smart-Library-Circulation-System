package gui;

import controller.LibraryManager;
import model.LibraryItem;

import javax.swing.*;
import java.awt.*;

/**
 * "View Items" tab: BorderLayout with the catalogue table in the CENTER and a
 * refresh/summary bar to the NORTH.
 */
public class ViewItemsPanel extends JPanel {

    private final LibraryManager manager;
    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel summaryLabel = new JLabel();

    public ViewItemsPanel(LibraryManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.setDefaultRenderer(Object.class, new ItemRowRenderer());
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topBar = new JPanel(new BorderLayout());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setMnemonic('R');
        refreshButton.setToolTipText("Reload the table from the current catalogue");
        refreshButton.addActionListener(e -> refresh());
        topBar.add(summaryLabel, BorderLayout.WEST);
        topBar.add(refreshButton, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setItems(manager.getDatabase().getItems());
        int total = manager.getDatabase().getItems().size();
        long available = manager.getDatabase().getItems().stream().filter(i -> !i.isBorrowed()).count();
        summaryLabel.setText(String.format("Total items: %d   |   Available: %d   |   Borrowed: %d",
                total, available, total - available));
    }

    public JTable getTable() { return table; }
    public ItemTableModel getTableModel() { return tableModel; }
}
