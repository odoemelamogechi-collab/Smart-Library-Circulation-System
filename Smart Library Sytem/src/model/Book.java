package model;

public class Book extends LibraryItem implements Borrowable {

    private String isbn;
    private String currentBorrowerId; // null if not borrowed

    public Book(String id, String title, String author, int year, String isbn) {
        super(id, title, author, year);
        this.isbn = isbn;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCurrentBorrowerId() { return currentBorrowerId; }

    @Override
    public String getCategory() { return "Book"; }

    @Override
    public String displayInfo() {
        return String.format("[Book] %s by %s (%d) | ISBN:%s | %s",
                getTitle(), getAuthor(), getYear(), isbn,
                isBorrowed() ? "Borrowed" : "Available");
    }

    @Override
    protected String extraJsonFields() {
        return "\"isbn\":\"" + escape(isbn) + "\"";
    }

    @Override
    public boolean borrowItem(String userId) {
        if (isBorrowed()) return false;
        setBorrowed(true);
        this.currentBorrowerId = userId;
        incrementAccessCount();
        return true;
    }

    @Override
    public boolean returnItem() {
        if (!isBorrowed()) return false;
        setBorrowed(false);
        this.currentBorrowerId = null;
        return true;
    }

    @Override
    public boolean isAvailable() { return !isBorrowed(); }
}
