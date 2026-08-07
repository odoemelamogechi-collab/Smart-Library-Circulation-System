package model;

import java.io.Serializable;

/**
 * Abstract superclass for every item that can live in the library catalogue.
 * Demonstrates encapsulation (private fields, public accessors) and provides
 * the hook (displayInfo / getCategory) used for polymorphic processing.
 */
public abstract class LibraryItem implements Serializable {

    private String id;
    private String title;
    private String author;
    private int year;
    private boolean borrowed;
    private int accessCount; // how many times this item has been viewed/borrowed - used by the frequency cache

    public LibraryItem(String id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.borrowed = false;
        this.accessCount = 0;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public boolean isBorrowed() { return borrowed; }
    public void setBorrowed(boolean borrowed) { this.borrowed = borrowed; }
    public int getAccessCount() { return accessCount; }
    public void incrementAccessCount() { this.accessCount++; }

    /** Every concrete item must say what category/type it belongs to (Book, Magazine, Journal...). */
    public abstract String getCategory();

    /** Every concrete item must be able to describe itself for the GUI / reports. */
    public abstract String displayInfo();

    /**
     * Serializes the item to a single JSON-like line. Kept in the base class so subclasses
     * only need to contribute their own extra fields via {@link #extraJsonFields()}.
     */
    public final String toJsonLine() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"type\":\"").append(getCategory()).append("\",");
        sb.append("\"id\":\"").append(escape(id)).append("\",");
        sb.append("\"title\":\"").append(escape(title)).append("\",");
        sb.append("\"author\":\"").append(escape(author)).append("\",");
        sb.append("\"year\":").append(year).append(",");
        sb.append("\"borrowed\":").append(borrowed).append(",");
        sb.append("\"accessCount\":").append(accessCount);
        String extra = extraJsonFields();
        if (extra != null && !extra.isEmpty()) {
            sb.append(",").append(extra);
        }
        sb.append("}");
        return sb.toString();
    }

    /** Subclasses override this to add their own fields to the JSON line (e.g. issueNumber). */
    protected String extraJsonFields() { return ""; }

    protected static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public String toString() {
        return displayInfo();
    }
}
