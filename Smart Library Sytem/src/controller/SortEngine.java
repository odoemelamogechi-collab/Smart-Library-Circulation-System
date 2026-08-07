package controller;

import model.LibraryItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * All sorting algorithms are implemented by hand (no Collections.sort) so the
 * assignment's "student-implemented sorting" requirement is met. Each algorithm
 * works against a Comparator so it can sort by title, author, or year.
 */
public class SortEngine {

    public enum Algorithm { SELECTION, INSERTION, MERGE, QUICK }
    public enum Key { TITLE, AUTHOR, YEAR }

    public static Comparator<LibraryItem> comparatorFor(Key key) {
        switch (key) {
            case AUTHOR: return Comparator.comparing(LibraryItem::getAuthor, String.CASE_INSENSITIVE_ORDER);
            case YEAR: return Comparator.comparingInt(LibraryItem::getYear);
            case TITLE:
            default: return Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER);
        }
    }

    public static List<LibraryItem> sort(List<LibraryItem> input, Algorithm algorithm, Key key) {
        List<LibraryItem> list = new ArrayList<>(input);
        Comparator<LibraryItem> cmp = comparatorFor(key);
        switch (algorithm) {
            case SELECTION: selectionSort(list, cmp); break;
            case INSERTION: insertionSort(list, cmp); break;
            case MERGE: mergeSort(list, 0, list.size() - 1, cmp); break;
            case QUICK: quickSort(list, 0, list.size() - 1, cmp); break;
        }
        return list;
    }

    // ---------- Selection Sort: O(n^2), repeatedly picks the minimum remaining element ----------
    public static void selectionSort(List<LibraryItem> list, Comparator<LibraryItem> cmp) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (cmp.compare(list.get(j), list.get(minIndex)) < 0) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                LibraryItem tmp = list.get(i);
                list.set(i, list.get(minIndex));
                list.set(minIndex, tmp);
            }
        }
    }

    // ---------- Insertion Sort: O(n^2), good for near-sorted lists ----------
    public static void insertionSort(List<LibraryItem> list, Comparator<LibraryItem> cmp) {
        int n = list.size();
        for (int i = 1; i < n; i++) {
            LibraryItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    // ---------- Merge Sort: O(n log n), stable, recursive divide-and-conquer ----------
    public static void mergeSort(List<LibraryItem> list, int left, int right, Comparator<LibraryItem> cmp) {
        if (left >= right) return; // base case
        int mid = (left + right) / 2;
        mergeSort(list, left, mid, cmp);
        mergeSort(list, mid + 1, right, cmp);
        merge(list, left, mid, right, cmp);
    }

    private static void merge(List<LibraryItem> list, int left, int mid, int right, Comparator<LibraryItem> cmp) {
        List<LibraryItem> leftHalf = new ArrayList<>(list.subList(left, mid + 1));
        List<LibraryItem> rightHalf = new ArrayList<>(list.subList(mid + 1, right + 1));
        int i = 0, j = 0, k = left;
        while (i < leftHalf.size() && j < rightHalf.size()) {
            if (cmp.compare(leftHalf.get(i), rightHalf.get(j)) <= 0) {
                list.set(k++, leftHalf.get(i++));
            } else {
                list.set(k++, rightHalf.get(j++));
            }
        }
        while (i < leftHalf.size()) list.set(k++, leftHalf.get(i++));
        while (j < rightHalf.size()) list.set(k++, rightHalf.get(j++));
    }

    // ---------- Quick Sort: O(n log n) average, recursive partition-based ----------
    public static void quickSort(List<LibraryItem> list, int low, int high, Comparator<LibraryItem> cmp) {
        if (low >= high) return; // base case
        int pivotIndex = partition(list, low, high, cmp);
        quickSort(list, low, pivotIndex - 1, cmp);
        quickSort(list, pivotIndex + 1, high, cmp);
    }

    private static int partition(List<LibraryItem> list, int low, int high, Comparator<LibraryItem> cmp) {
        LibraryItem pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (cmp.compare(list.get(j), pivot) <= 0) {
                i++;
                LibraryItem tmp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, tmp);
            }
        }
        LibraryItem tmp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, tmp);
        return i + 1;
    }
}
