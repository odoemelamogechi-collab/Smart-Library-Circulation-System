package controller;

import model.LibraryDatabase;
import model.LibraryItem;
import model.UserAccount;
import utils.IDGenerator;

import java.util.Map;
import java.util.Stack;

/**
 * Central controller the GUI talks to for catalogue administration.
 * Owns the undo Stack (API requirement: Stack for undoing last admin operation).
 */
public class LibraryManager {

    private final LibraryDatabase database;
    private final Stack<AdminAction> undoStack = new Stack<>();

    public LibraryManager(LibraryDatabase database) {
        this.database = database;
    }

    public LibraryDatabase getDatabase() { return database; }

    /** Adds an item and records an undoable action that removes it again. */
    public void addItem(LibraryItem item) {
        database.addItem(item);
        undoStack.push(new AdminAction() {
            @Override public void undo() { database.removeItem(item.getId()); }
            @Override public String describe() { return "Add item " + item.getTitle(); }
        });
        database.refreshFrequentItemsCache();
    }

    /** Deletes an item and records an undoable action that re-adds it. */
    public boolean deleteItem(String itemId) {
        LibraryItem removed = database.findById(itemId);
        if (removed == null) return false;
        database.removeItem(itemId);
        undoStack.push(new AdminAction() {
            @Override public void undo() { database.addItem(removed); }
            @Override public String describe() { return "Delete item " + removed.getTitle(); }
        });
        database.refreshFrequentItemsCache();
        return true;
    }

    public UserAccount registerUser(String name) {
        UserAccount user = new UserAccount(IDGenerator.nextUserId(), name);
        database.addUser(user);
        return user;
    }

    /** Pops and reverses the most recent admin operation. Returns its description, or null if none. */
    public String undoLastAction() {
        if (undoStack.isEmpty()) return null;
        AdminAction action = undoStack.pop();
        action.undo();
        database.refreshFrequentItemsCache();
        return action.describe();
    }

    public boolean hasUndoableAction() { return !undoStack.isEmpty(); }

    /**
     * Polymorphism requirement: a single function that processes ANY LibraryItem
     * subtype uniformly, regardless of whether it's a Book, Magazine, or Journal.
     * Used by the reminders timer / status bar to build a one-line summary.
     */
    public String processItemPolymorphically(LibraryItem item) {
        return item.displayInfo() + "  [category=" + item.getCategory() + "]";
    }

    public Map<String, Integer> getCategoryDistribution() {
        return database.countByCategory();
    }
}
