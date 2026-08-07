package gui;

import controller.BorrowController;
import controller.LibraryManager;
import model.LibraryDatabase;
import model.UserAccount;
import utils.FileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Top-level window. BorderLayout: menu bar (implicit NORTH via JFrame), the
 * JTabbedPane in CENTER, and a status bar in SOUTH. Also owns the
 * javax.swing.Timer that periodically checks for overdue items (event-driven,
 * timer-triggered reminders).
 */
public class MainWindow extends JFrame {

    private final LibraryManager manager;
    private final BorrowController borrowController;

    private final JLabel statusBar = new JLabel("Ready.");
    private ViewItemsPanel viewItemsPanel;
    private SearchSortPanel searchSortPanel;

    public MainWindow(LibraryManager manager, BorrowController borrowController) {
        super("Smart Library Circulation & Automation System (SLCAS)");
        this.manager = manager;
        this.borrowController = borrowController;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        viewItemsPanel = new ViewItemsPanel(manager);
        BorrowPanel borrowPanel = new BorrowPanel(manager, borrowController, viewItemsPanel);
        AdminPanel adminPanel = new AdminPanel(manager, viewItemsPanel);
        searchSortPanel = new SearchSortPanel(manager);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("View Items", viewItemsPanel);
        tabs.addTab("Borrow/Return", borrowPanel);
        tabs.addTab("Admin", adminPanel);
        tabs.addTab("Search & Sort", searchSortPanel);
        tabs.setMnemonicAt(0, KeyEvent.VK_1);
        tabs.setMnemonicAt(1, KeyEvent.VK_2);
        tabs.setMnemonicAt(2, KeyEvent.VK_3);
        tabs.setMnemonicAt(3, KeyEvent.VK_4);

        // Keep the Search & Sort tab's working copy fresh whenever the user switches to it.
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == searchSortPanel) {
                searchSortPanel.refreshWorkingList();
            }
            if (tabs.getSelectedComponent() == viewItemsPanel) {
                viewItemsPanel.refresh();
            }
        });

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmAndExit();
            }
        });

        startOverdueReminderTimer();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        JMenuItem saveItem = new JMenuItem("Save Data");
        saveItem.setMnemonic('S');
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> saveData());

        JMenuItem importItem = new JMenuItem("Import Catalogue...");
        importItem.setMnemonic('I');
        importItem.addActionListener(e -> importCatalogue());

        JMenuItem exportItem = new JMenuItem("Export Catalogue...");
        exportItem.setMnemonic('E');
        exportItem.addActionListener(e -> exportCatalogue());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic('X');
        exitItem.addActionListener(e -> confirmAndExit());

        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(importItem);
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic('E');
        JMenuItem undoItem = new JMenuItem("Undo Last Admin Action");
        undoItem.setMnemonic('U');
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> {
            String desc = manager.undoLastAction();
            statusBar.setText(desc == null ? "Nothing to undo." : "Undone: " + desc);
            viewItemsPanel.refresh();
        });
        editMenu.add(undoItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Smart Library Circulation & Automation System\nCOS 202 Project",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private void saveData() {
        try {
            FileHandler.saveAll(manager.getDatabase());
            statusBar.setText("Data saved to " + FileHandler.DEFAULT_ITEMS_FILE + " and " + FileHandler.DEFAULT_USERS_FILE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void importCatalogue() {
        JFileChooser chooser = new JFileChooser(new File("data"));
        chooser.setDialogTitle("Import Catalogue (JSON lines)");
        int choice = chooser.showOpenDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            try {
                FileHandler.loadItems(manager.getDatabase(), chooser.getSelectedFile().getAbsolutePath());
                viewItemsPanel.refresh();
                searchSortPanel.refreshWorkingList();
                statusBar.setText("Imported catalogue from " + chooser.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Import failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportCatalogue() {
        JFileChooser chooser = new JFileChooser(new File("data"));
        chooser.setDialogTitle("Export Catalogue (JSON lines)");
        chooser.setSelectedFile(new File("items_export.json"));
        int choice = chooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            try {
                FileHandler.saveItems(manager.getDatabase(), chooser.getSelectedFile().getAbsolutePath());
                statusBar.setText("Exported catalogue to " + chooser.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void confirmAndExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Save data before exiting?", "Exit",
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) return;
        if (choice == JOptionPane.YES_OPTION) saveData();
        System.exit(0);
    }

    /**
     * Event-driven / timer requirement: every 20 seconds, scan for overdue users
     * and update the status bar so librarians see reminders without asking for them.
     */
    private void startOverdueReminderTimer() {
        Timer timer = new Timer(20000, e -> {
            List<UserAccount> overdueUsers = manager.getDatabase().usersWithOverdueItems();
            if (!overdueUsers.isEmpty()) {
                statusBar.setText("Reminder: " + overdueUsers.size() + " user(s) currently have overdue items.");
            }
        });
        timer.setRepeats(true);
        timer.start();
    }
}
