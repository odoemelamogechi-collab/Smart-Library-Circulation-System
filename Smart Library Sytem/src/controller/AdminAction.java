package controller;

/**
 * Command-pattern interface: every admin operation that should be undoable
 * (add item, delete item, ...) implements this so it can be pushed onto the
 * undo Stack in LibraryManager.
 */
public interface AdminAction {
    /** Reverses the effect of this action. */
    void undo();

    /** Short human-readable description shown in the GUI's "last action" label. */
    String describe();
}
