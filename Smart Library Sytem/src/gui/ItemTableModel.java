package gui;

import model.LibraryItem;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Table model that presents a List<LibraryItem> as rows in a JTable.
 * Kept separate from the model classes so the GUI's view logic doesn't
 * leak into the domain layer.
 */
public class ItemTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Title", "Author", "Year", "Category", "Status", "Accesses"};
    private List<LibraryItem> rows = new ArrayList<>();

    public void setItems(List<LibraryItem> items) {
        this.rows = new ArrayList<>(items);
        fireTableDataChanged();
    }

    public LibraryItem getItemAt(int row) { return rows.get(row); }

    @Override
    public int getRowCount() { return rows.size(); }

    @Override
    public int getColumnCount() { return COLUMNS.length; }

    @Override
    public String getColumnName(int column) { return COLUMNS[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        LibraryItem item = rows.get(rowIndex);
        switch (columnIndex) {
            case 0: return item.getId();
            case 1: return item.getTitle();
            case 2: return item.getAuthor();
            case 3: return item.getYear();
            case 4: return item.getCategory();
            case 5: return item.isBorrowed() ? "Borrowed" : "Available";
            case 6: return item.getAccessCount();
            default: return "";
        }
    }

    @Override
    public boolean isCellEditable(int row, int col) { return false; }
}
