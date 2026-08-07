package model;

public class Journal extends LibraryItem implements Borrowable {

    private String field; // e.g. "Computer Science"
    private String volume;
    private String currentBorrowerId;

    public Journal(String id, String title, String author, int year, String field, String volume) {
        super(id, title, author, year);
        this.field = field;
        this.volume = volume;
    }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }

    @Override
    public String getCategory() { return "Journal"; }

    @Override
    public String displayInfo() {
        return String.format("[Journal] %s Vol.%s (%d) | Field: %s | %s",
                getTitle(), volume, getYear(), field,
                isBorrowed() ? "Borrowed" : "Available");
    }

    @Override
    protected String extraJsonFields() {
        return "\"field\":\"" + escape(field) + "\",\"volume\":\"" + escape(volume) + "\"";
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
