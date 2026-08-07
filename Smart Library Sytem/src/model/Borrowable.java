package model;

/**
 * Contract for anything that can be borrowed and returned in the library system.
 */
public interface Borrowable {
    boolean borrowItem(String userId);
    boolean returnItem();
    boolean isAvailable();
}
