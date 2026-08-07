package gui;

import controller.LibraryManager;
import model.Book;
import model.Journal;
import model.LibraryItem;
import model.Magazine;
import model.UserAccount;
import utils.FileHandler;
import utils.IDGenerator;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * "Admin" tab. Combines several advanced GUI techniques:
 *  - CardLayout to swap the item-detail fields depending on the chosen type (dynamic components)
 *  - A JFileChooser to export generated reports to disk
 *  - Input validation via dialog popups
 *  - An undo button wired to the LibraryManager's Stack-based undo
 */
public class AdminPanel extends JPanel {

    private final LibraryManager manager;
    private final ViewItemsPanel viewItemsPanel;

    // Add-item form
    private final JTextField titleField = new JTextField(16);
    private final JTextField authorField = new JTextField(16);
    private final JTextField yearField = new JTextField(6);
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "Magazine", "Journal"});
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel dynamicFieldsPanel = new JPanel(cardLayout);

    // Book card
    private final JTextField isbnField = new JTextField(14);
    // Magazine card
    private final JTextField issueNumberField = new JTextField(6);
    // Journal card
    private final JTextField fieldField = new JTextField(14);
    private final JTextField volumeField = new JTextField(6);

    // Delete / undo
    private final JTextField deleteIdField = new JTextField(12);
    private final JLabel lastActionLabel = new JLabel("No admin actions yet.");

    // Reports
    private final JTextArea reportArea = new JTextArea(14, 50);

    public AdminPanel(LibraryManager manager, ViewItemsPanel viewItemsPanel) {
        this.manager = manager;
        this.viewItemsPanel = viewItemsPanel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane inner = new JTabbedPane();
        inner.addTab("Add / Delete Items", buildAddDeletePanel());
        inner.addTab("Reports", buildReportsPanel());
        add(inner, BorderLayout.CENTER);
    }

    private JPanel buildAddDeletePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // ---- Common fields + type selector ----
        JPanel commonPanel = new JPanel(new GridBagLayout());
        commonPanel.setBorder(BorderFactory.createTitledBorder("New Item"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; commonPanel.add(new JLabel("Type:"), gc);
        gc.gridx = 1; commonPanel.add(typeCombo, gc);

        gc.gridx = 0; gc.gridy = 1; commonPanel.add(new JLabel("Title:"), gc);
        gc.gridx = 1; commonPanel.add(titleField, gc);

        gc.gridx = 0; gc.gridy = 2; commonPanel.add(new JLabel("Author/Editor:"), gc);
        gc.gridx = 1; commonPanel.add(authorField, gc);

        gc.gridx = 0; gc.gridy = 3; commonPanel.add(new JLabel("Year:"), gc);
        gc.gridx = 1; commonPanel.add(yearField, gc);

        // Book card
        JPanel bookCard = new JPanel(new GridBagLayout());
        GridBagConstraints bgc = new GridBagConstraints();
        bgc.insets = new Insets(5, 5, 5, 5);
        bgc.gridx = 0; bgc.gridy = 0; bookCard.add(new JLabel("ISBN:"), bgc);
        bgc.gridx = 1; bookCard.add(isbnField, bgc);

        // Magazine card
        JPanel magazineCard = new JPanel(new GridBagLayout());
        GridBagConstraints mgc = new GridBagConstraints();
        mgc.insets = new Insets(5, 5, 5, 5);
        mgc.gridx = 0; mgc.gridy = 0; magazineCard.add(new JLabel("Issue Number:"), mgc);
        mgc.gridx = 1; magazineCard.add(issueNumberField, mgc);

        // Journal card
        JPanel journalCard = new JPanel(new GridBagLayout());
        GridBagConstraints jgc = new GridBagConstraints();
        jgc.insets = new Insets(5, 5, 5, 5);
        jgc.gridx = 0; jgc.gridy = 0; journalCard.add(new JLabel("Field:"), jgc);
        jgc.gridx = 1; journalCard.add(fieldField, jgc);
        jgc.gridx = 0; jgc.gridy = 1; journalCard.add(new JLabel("Volume:"), jgc);
        jgc.gridx = 1; journalCard.add(volumeField, jgc);

        dynamicFieldsPanel.add(bookCard, "Book");
        dynamicFieldsPanel.add(magazineCard, "Magazine");
        dynamicFieldsPanel.add(journalCard, "Journal");
        dynamicFieldsPanel.setBorder(BorderFactory.createTitledBorder("Type-specific details"));

        typeCombo.addActionListener(e -> cardLayout.show(dynamicFieldsPanel, (String) typeCombo.getSelectedItem()));

        JButton addButton = new JButton("Add Item");
        addButton.setMnemonic('A');
        addButton.setToolTipText("Add this item to the catalogue");
        addButton.addActionListener(e -> addItem());

        JPanel formWrapper = new JPanel();
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.add(commonPanel);
        formWrapper.add(dynamicFieldsPanel);
        JPanel addButtonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButtonRow.add(addButton);
        formWrapper.add(addButtonRow);

        // ---- Delete / Undo ----
        JPanel deletePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deletePanel.setBorder(BorderFactory.createTitledBorder("Delete / Undo"));
        deletePanel.add(new JLabel("Item ID:"));
        deletePanel.add(deleteIdField);
        JButton deleteButton = new JButton("Delete Item");
        deleteButton.setMnemonic('D');
        deleteButton.setToolTipText("Remove this item from the catalogue (undoable)");
        deleteButton.addActionListener(e -> deleteItem());
        JButton undoButton = new JButton("Undo Last Action");
        undoButton.setMnemonic('U');
        undoButton.setToolTipText("Reverse the most recent add/delete (Ctrl+Z)");
        undoButton.addActionListener(e -> undoLast());
        deletePanel.add(deleteButton);
        deletePanel.add(undoButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(deletePanel, BorderLayout.NORTH);
        south.add(lastActionLabel, BorderLayout.SOUTH);

        panel.add(formWrapper, BorderLayout.NORTH);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton generateButton = new JButton("Generate Reports");
        generateButton.setMnemonic('G');
        generateButton.setToolTipText("Most borrowed items, overdue users, category distribution");
        generateButton.addActionListener(e -> generateReports());

        JButton exportButton = new JButton("Export Report...");
        exportButton.setMnemonic('E');
        exportButton.setToolTipText("Save the report above to a text file");
        exportButton.addActionListener(e -> exportReport());

        buttonRow.add(generateButton);
        buttonRow.add(exportButton);
        panel.add(buttonRow, BorderLayout.NORTH);
        return panel;
    }

    private void addItem() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();

        if (title.isEmpty() || author.isEmpty() || yearText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title, Author, and Year are all required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year must be a whole number, e.g. 2020.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = IDGenerator.nextItemId();
        LibraryItem item;
        try {
            switch (type) {
                case "Book":
                    if (isbnField.getText().trim().isEmpty()) throw new IllegalArgumentException("ISBN is required for a Book.");
                    item = new Book(id, title, author, year, isbnField.getText().trim());
                    break;
                case "Magazine":
                    int issue = Integer.parseInt(issueNumberField.getText().trim());
                    item = new Magazine(id, title, author, year, issue);
                    break;
                case "Journal":
                    if (fieldField.getText().trim().isEmpty() || volumeField.getText().trim().isEmpty())
                        throw new IllegalArgumentException("Field and Volume are required for a Journal.");
                    item = new Journal(id, title, author, year, fieldField.getText().trim(), volumeField.getText().trim());
                    break;
                default:
                    return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Issue Number must be a whole number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        manager.addItem(item);
        lastActionLabel.setText("Added: " + item.displayInfo());
        clearAddForm();
        viewItemsPanel.refresh();
    }

    private void clearAddForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        isbnField.setText("");
        issueNumberField.setText("");
        fieldField.setText("");
        volumeField.setText("");
    }

    private void deleteItem() {
        String id = deleteIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an item ID to delete.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean removed = manager.deleteItem(id);
        if (removed) {
            lastActionLabel.setText("Deleted item " + id);
            deleteIdField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "No item found with ID " + id, "Error", JOptionPane.ERROR_MESSAGE);
        }
        viewItemsPanel.refresh();
    }

    private void undoLast() {
        String description = manager.undoLastAction();
        if (description == null) {
            JOptionPane.showMessageDialog(this, "There is nothing to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            lastActionLabel.setText("Undone: " + description);
        }
        viewItemsPanel.refresh();
    }

    private void generateReports() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Most Borrowed Items ===\n");
        List<LibraryItem> top = manager.getDatabase().mostBorrowedItems(5);
        if (top.isEmpty()) {
            sb.append("(no items yet)\n");
        }
        for (LibraryItem item : top) {
            sb.append(String.format("  %-10s %-30s accesses=%d%n", item.getId(), item.getTitle(), item.getAccessCount()));
        }

        sb.append("\n=== Users With Overdue Items ===\n");
        List<UserAccount> overdue = manager.getDatabase().usersWithOverdueItems();
        if (overdue.isEmpty()) {
            sb.append("(no users currently overdue)\n");
        }
        for (UserAccount u : overdue) {
            sb.append(String.format("  %-20s overdueItems=%d  estimatedFine=%.2f%n",
                    u.toString(), u.countOverdueItems(), u.computeOverdueCharge()));
        }

        sb.append("\n=== Category Distribution ===\n");
        Map<String, Integer> dist = manager.getCategoryDistribution();
        if (dist.isEmpty()) {
            sb.append("(catalogue is empty)\n");
        }
        for (Map.Entry<String, Integer> e : dist.entrySet()) {
            sb.append(String.format("  %-12s %d%n", e.getKey(), e.getValue()));
        }

        reportArea.setText(sb.toString());
    }

    private void exportReport() {
        if (reportArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Generate a report first.", "Nothing to export", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report");
        chooser.setSelectedFile(new File("library_report.txt"));
        int choice = chooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            try {
                FileHandler.exportTextReport(reportArea.getText(), chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Report exported successfully.", "Export", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to export: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
