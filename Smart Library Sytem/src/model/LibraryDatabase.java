package model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Central in-memory data store for the whole system.
 * Demonstrates encapsulation + composition: it OWNS its collections,
 * nothing outside this class can mutate them without going through its methods.
 */
public class LibraryDatabase {

    /** Every item currently known to the library (API requirement: ArrayList). */
    private final ArrayList<LibraryItem> items = new ArrayList<>();

    /** Every registered patron. */
    private final Map<String, UserAccount> users = new HashMap<>();

    /** One reservation waitlist (Queue) per item id (API requirement: Queue). */
    private final Map<String, Queue<String>> reservationQueues = new HashMap<>();

    /** Fixed-size array cache of the most frequently accessed items (API requirement: Array). */
    private static final int CACHE_SIZE = 5;
    private final LibraryItem[] frequentItemsCache = new LibraryItem[CACHE_SIZE];

    // ---------- Items ----------

    public void addItem(LibraryItem item) {
        items.add(item);
        reservationQueues.put(item.getId(), new LinkedList<>());
    }

    public boolean removeItem(String itemId) {
        LibraryItem toRemove = findById(itemId);
        if (toRemove == null) return false;
        items.remove(toRemove);
        reservationQueues.remove(itemId);
        return true;
    }

    public ArrayList<LibraryItem> getItems() { return items; }

    public LibraryItem findById(String itemId) {
        for (LibraryItem it : items) {
            if (it.getId().equals(itemId)) return it;
        }
        return null;
    }

    // ---------- Users ----------

    public void addUser(UserAccount user) { users.put(user.getUserId(), user); }
    public UserAccount findUser(String userId) { return users.get(userId); }
    public Map<String, UserAccount> getUsers() { return users; }

    // ---------- Reservation queues (Queue API requirement) ----------

    public Queue<String> getReservationQueue(String itemId) {
        return reservationQueues.computeIfAbsent(itemId, k -> new LinkedList<>());
    }

    public void enqueueReservation(String itemId, String userId) {
        getReservationQueue(itemId).offer(userId);
    }

    /** Pops the next user waiting for an item, or null if nobody is waiting. */
    public String dequeueNextReservation(String itemId) {
        Queue<String> q = reservationQueues.get(itemId);
        return (q == null) ? null : q.poll();
    }

    // ---------- Most Frequently Accessed cache (Array API requirement) ----------

    /**
     * Re-scans all items and keeps the top CACHE_SIZE most-accessed ones in the
     * fixed-size array cache. Uses simple selection to fill the array.
     */
    public void refreshFrequentItemsCache() {
        for (int i = 0; i < CACHE_SIZE; i++) frequentItemsCache[i] = null;

        ArrayList<LibraryItem> pool = new ArrayList<>(items);
        for (int slot = 0; slot < CACHE_SIZE && !pool.isEmpty(); slot++) {
            LibraryItem best = pool.get(0);
            for (LibraryItem candidate : pool) {
                if (candidate.getAccessCount() > best.getAccessCount()) {
                    best = candidate;
                }
            }
            frequentItemsCache[slot] = best;
            pool.remove(best);
        }
    }

    public LibraryItem[] getFrequentItemsCache() { return frequentItemsCache; }

    // ---------- Recursion requirement: recursively total items per category ----------

    /**
     * Recursively walks the item list and returns counts keyed by category
     * (Book/Magazine/Journal). Demonstrates a recursive component distinct from search.
     */
    public Map<String, Integer> countByCategory() {
        Map<String, Integer> counts = new HashMap<>();
        countByCategoryRecursive(items, 0, counts);
        return counts;
    }

    private void countByCategoryRecursive(List<LibraryItem> list, int index, Map<String, Integer> counts) {
        if (index >= list.size()) {
            return; // base case
        }
        LibraryItem current = list.get(index);
        counts.merge(current.getCategory(), 1, Integer::sum);
        countByCategoryRecursive(list, index + 1, counts); // recursive case
    }

    // ---------- Reports ----------

    public List<LibraryItem> mostBorrowedItems(int topN) {
        ArrayList<LibraryItem> sorted = new ArrayList<>(items);
        sorted.sort((a, b) -> b.getAccessCount() - a.getAccessCount());
        return sorted.subList(0, Math.min(topN, sorted.size()));
    }

    public List<UserAccount> usersWithOverdueItems() {
        List<UserAccount> result = new ArrayList<>();
        for (UserAccount u : users.values()) {
            if (u.hasOverdueItems()) result.add(u);
        }
        return result;
    }
}
