package controller;

import model.LibraryItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Search algorithms implemented by hand. Binary search requires the list to already
 * be sorted on the field being searched - the GUI is responsible for choosing linear
 * search on unsorted data and binary/recursive search once a sort has been applied.
 */
public class SearchEngine {

    public enum Field { TITLE, AUTHOR }

    /** Linear search: works on any list, sorted or not. O(n). */
    public static List<LibraryItem> linearSearch(List<LibraryItem> items, String query, Field field) {
        List<LibraryItem> results = new ArrayList<>();
        String needle = query.toLowerCase();
        for (LibraryItem item : items) {
            String haystack = (field == Field.TITLE ? item.getTitle() : item.getAuthor()).toLowerCase();
            if (haystack.contains(needle)) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * Binary search: requires a list ALREADY sorted (ascending) on the given field.
     * Returns an exact-match item, or null. O(log n).
     * Since titles/authors may not be unique and we want "contains" style matching
     * for the UI, this performs an exact-match binary search and is used only when
     * the caller has already sorted the data by that field.
     */
    public static LibraryItem binarySearch(List<LibraryItem> sortedItems, String exactQuery, Field field) {
        int low = 0, high = sortedItems.size() - 1;
        String target = exactQuery.toLowerCase();
        while (low <= high) {
            int mid = (low + high) / 2;
            String midVal = (field == Field.TITLE ? sortedItems.get(mid).getTitle() : sortedItems.get(mid).getAuthor()).toLowerCase();
            int cmp = midVal.compareTo(target);
            if (cmp == 0) return sortedItems.get(mid);
            else if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        return null; // not found
    }

    /**
     * Recursive search (recursion requirement): recursively scans the catalogue for a
     * title/author match instead of using a loop. O(n), same complexity class as
     * linear search, but implemented as recursion per the assignment's recursion criterion.
     */
    public static List<LibraryItem> recursiveSearch(List<LibraryItem> items, String query, Field field) {
        List<LibraryItem> results = new ArrayList<>();
        recursiveSearchHelper(items, query.toLowerCase(), field, 0, results);
        return results;
    }

    private static void recursiveSearchHelper(List<LibraryItem> items, String needle, Field field, int index, List<LibraryItem> results) {
        if (index >= items.size()) {
            return; // base case: reached the end of the catalogue
        }
        LibraryItem current = items.get(index);
        String haystack = (field == Field.TITLE ? current.getTitle() : current.getAuthor()).toLowerCase();
        if (haystack.contains(needle)) {
            results.add(current);
        }
        recursiveSearchHelper(items, needle, field, index + 1, results); // recursive case
    }
}
