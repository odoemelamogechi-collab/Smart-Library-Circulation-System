package gui;

import controller.LibraryManager;
import controller.SearchEngine;
import controller.SortEngine;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import model.LibraryItem;

/** 
 "Search & Sort" tab. Lets the user pick which student-implemented algorithm
 * to run via combo boxes (GUI dropdown requirement), and shows results in a table.
 */
public class SearchSortPanel extends JPanel {

    private final LibraryManager manager;

    private final JTextField queryField = new JTextField(16);
    private final JComboBox<SearchEngine.Field> searchFieldCombo = new JComboBox<>(SearchEngine.Field.values());
    private final JComboBox<String> searchAlgoCombo = new JComboBox<>(new String[]{"Linear Search", "Binary Search", "Recursive Search"});

    private final JComboBox<SortEngine.Key> sortKeyCombo = new JComboBox<>(SortEngine.Key.values());
    private final JComboBox<SortEngine.Algorithm> sortAlgoCombo = new JComboBox<>(SortEngine.Algorithm.values());

    private final ItemTableModel resultsModel = new ItemTableModel();
    private final JTable resultsTable = new JTable(resultsModel);
    private final JLabel statusLabel = new JLabel(" ");

    /** Tracks whether the results are currently sorted, and by which field - binary search needs this. */
    private boolean currentlySorted = false;
    private SortEngine.Key sortedByKey = null;
    private List<LibraryItem> workingList = new ArrayList<>();

    public SearchSortPanel(LibraryManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.setBorder(BorderFactory.createTitledBorder("Search"));
        searchRow.add(new JLabel("Query:"));
        searchRow.add(queryField);
        searchRow.add(new JLabel("Field:"));
        searchRow.add(searchFieldCombo);
        searchRow.add(new JLabel("Algorithm:"));
        searchRow.add(searchAlgoCombo);
        JButton searchButton = new JButton("Search");
        searchButton.setMnemonic('S');
        searchButton.setToolTipText("Binary search requires the list to be sorted by the chosen field first");
        searchButton.addActionListener(e -> doSearch());
        searchRow.add(searchButton);

        JPanel sortRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortRow.setBorder(BorderFactory.createTitledBorder("Sort Catalogue"));
        sortRow.add(new JLabel("Sort by:"));
        sortRow.add(sortKeyCombo);
        sortRow.add(new JLabel("Algorithm:"));
        sortRow.add(sortAlgoCombo);
        JButton sortButton = new JButton("Sort");
        sortButton.setMnemonic('O');
        sortButton.setToolTipText("Sort the whole catalogue using the chosen algorithm");
        sortButton.addActionListener(e -> doSort());
        sortRow.add(sortButton);

        controls.add(searchRow);
        controls.add(sortRow);

        resultsTable.setDefaultRenderer(Object.class, new ItemRowRenderer());
        resultsTable.setRowHeight(24);

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        refreshWorkingList();
    }

    /** Called by MainWindow whenever the catalogue changes elsewhere, so results stay fresh. */
    public void refreshWorkingList() {
        workingList = new ArrayList<>(manager.getDatabase().getItems());
        currentlySorted = false;
        sortedByKey = null;
        resultsModel.setItems(workingList);
    }

    private void doSearch() {
        String query = queryField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a search term.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SearchEngine.Field field = (SearchEngine.Field) searchFieldCombo.getSelectedItem();
        String algo = (String) searchAlgoCombo.getSelectedItem();
        List<LibraryItem> results = new ArrayList<>();

        if ("Linear Search".equals(algo)) {
            results = SearchEngine.linearSearch(workingList, query, field);
        } else if ("Recursive Search".equals(algo)) {
            results = SearchEngine.recursiveSearch(workingList, query, field);
        } else { // Binary Search
            boolean sortMatchesField = currentlySorted &&
                    ((field == SearchEngine.Field.TITLE && sortedByKey == SortEngine.Key.TITLE) ||
                     (field == SearchEngine.Field.AUTHOR && sortedByKey == SortEngine.Key.AUTHOR));
            if (!sortMatchesField) {
                JOptionPane.showMessageDialog(this,
                        "Binary search needs the catalogue sorted by " + field + " first.\nUse the Sort controls below, then search again.",
                        "Sort Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LibraryItem found = SearchEngine.binarySearch(workingList, query, field);
            if (found != null) results.add(found);
        }

        resultsModel.setItems(results);
        statusLabel.setText(results.size() + " result(s) found using " + algo + ".");
    }

    private void doSort() {
        SortEngine.Key key = (SortEngine.Key) sortKeyCombo.getSelectedItem();
        SortEngine.Algorithm algo = (SortEngine.Algorithm) sortAlgoCombo.getSelectedItem();
        workingList = SortEngine.sort(workingList, algo, key);
        currentlySorted = true;
        sortedByKey = key;
        resultsModel.setItems(workingList);
        statusLabel.setText("Catalogue sorted by " + key + " using " + algo + " sort.");
    }
}
