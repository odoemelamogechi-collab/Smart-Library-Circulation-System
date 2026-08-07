package model;

public class Magazine extends LibraryItem implements Borrowable {

    private int issueNumber;
    private String currentBorrowerId;

    public Magazine(String id, String title, String author, int year, int issueNumber) {
        super(id, title, author, year);
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber() { return issueNumber; }
    public void setIssueNumber(int issueNumber) { this.issueNumber = issueNumber; }

    @Override
    public String getCategory() { return "Magazine"; }

    @Override
    public String displayInfo() {
        return String.format("[Magazine] %s - Issue #%d (%d) | Editor: %s | %s",
                getTitle(), issueNumber, getYear(), getAuthor(),
                isBorrowed() ? "Borrowed" : "Available");
    }

    @Override
    protected String extraJsonFields() {
        return "\"issueNumber\":" + issueNumber;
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
