import controller.BorrowController;
import controller.LibraryManager;
import gui.MainWindow;
import model.Book;
import model.Journal;
import model.LibraryDatabase;
import model.Magazine;
import model.UserAccount;
import utils.FileHandler;
import utils.IDGenerator;

import javax.swing.*;
import java.io.IOException;

/**
 * Entry point for the Smart Library Circulation & Automation System (SLCAS).
 * Loads any previously saved data, seeds a couple of demo records the first
 * time it is run, then launches the Swing GUI on the Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        LibraryDatabase database = new LibraryDatabase();

        try {
            FileHandler.loadAll(database);
        } catch (IOException e) {
            System.err.println("Could not load saved data (starting fresh): " + e.getMessage());
        }

        if (database.getItems().isEmpty()) {
            seedDemoData(database);
        }
        database.refreshFrequentItemsCache();

        LibraryManager manager = new LibraryManager(database);
        BorrowController borrowController = new BorrowController(database);

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(manager, borrowController);
            window.setVisible(true);
        });
    }

    private static void seedDemoData(LibraryDatabase database) {
        database.addItem(new Book(IDGenerator.nextItemId(), "Clean Code", "Robert C. Martin", 2008, "978-0132350884"));
        database.addItem(new Book(IDGenerator.nextItemId(), "Introduction to Algorithms", "Thomas Cormen", 2009, "978-0262033848"));
        database.addItem(new Book(IDGenerator.nextItemId(), "The Pragmatic Programmer", "Andrew Hunt", 1999, "978-0201616224"));
        database.addItem(new Magazine(IDGenerator.nextItemId(), "National Geographic", "Editorial Team", 2024, 245));
        database.addItem(new Magazine(IDGenerator.nextItemId(), "TIME", "Editorial Team", 2023, 118));
        database.addItem(new Journal(IDGenerator.nextItemId(), "Journal of Machine Learning Research", "Various Authors", 2022, "Computer Science", "23"));

        UserAccount demoUser = new UserAccount(IDGenerator.nextUserId(), "Demo Student");
        database.addUser(demoUser);
    }
}
