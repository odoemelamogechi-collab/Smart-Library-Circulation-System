package controller;

import model.Borrowable;
import model.LibraryDatabase;
import model.LibraryItem;
import model.UserAccount;

/**
 * Coordinates borrowing and returning of items, including the reservation
 * waitlist (Queue) that kicks in when a popular item is already checked out.
 */
public class BorrowController {

    private final LibraryDatabase database;

    public BorrowController(LibraryDatabase database) {
        this.database = database;
    }

    public enum Result { SUCCESS, RESERVED, NOT_FOUND, NOT_BORROWABLE, USER_NOT_FOUND, NOT_BORROWED }

    /**
     * Attempts to borrow an item. If it's already out, the requesting user is
     * placed on the reservation queue instead of borrowing it directly.
     */
    public Result borrow(String itemId, String userId) {
        LibraryItem item = database.findById(itemId);
        UserAccount user = database.findUser(userId);
        if (item == null) return Result.NOT_FOUND;
        if (user == null) return Result.USER_NOT_FOUND;
        if (!(item instanceof Borrowable)) return Result.NOT_BORROWABLE;

        Borrowable borrowable = (Borrowable) item;
        if (!borrowable.isAvailable()) {
            database.enqueueReservation(itemId, userId);
            return Result.RESERVED;
        }
        borrowable.borrowItem(userId);
        user.recordBorrow(itemId);
        return Result.SUCCESS;
    }

    /**
     * Returns an item. If someone is waiting on the reservation queue, the item is
     * immediately handed to them (borrowed on their behalf) rather than sitting idle.
     */
    public Result returnItem(String itemId, String userId) {
        LibraryItem item = database.findById(itemId);
        UserAccount user = database.findUser(userId);
        if (item == null) return Result.NOT_FOUND;
        if (user == null) return Result.USER_NOT_FOUND;
        if (!(item instanceof Borrowable)) return Result.NOT_BORROWABLE;

        Borrowable borrowable = (Borrowable) item;
        if (!item.isBorrowed()) return Result.NOT_BORROWED;

        borrowable.returnItem();
        user.recordReturn(itemId);

        String nextUserId = database.dequeueNextReservation(itemId);
        if (nextUserId != null) {
            UserAccount nextUser = database.findUser(nextUserId);
            if (nextUser != null) {
                borrowable.borrowItem(nextUserId);
                nextUser.recordBorrow(itemId);
            }
        }
        database.refreshFrequentItemsCache();
        return Result.SUCCESS;
    }

    public int reservationQueueSize(String itemId) {
        return database.getReservationQueue(itemId).size();
    }
}
