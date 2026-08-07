package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a library patron. Composition: a UserAccount HAS-A borrowing history
 * and a map of currently-held items with their due dates.
 */
public class UserAccount implements Serializable {

    public static final int LOAN_PERIOD_DAYS = 14;
    public static final double FINE_PER_DAY = 50.0; // currency units per overdue day

    private String userId;
    private String name;
    private List<String> borrowingHistory; // item IDs, in the order they were borrowed
    private Map<String, LocalDate> activeLoans; // itemId -> due date

    public UserAccount(String userId, String name) {
        this.userId = userId;
        this.name = name;
        this.borrowingHistory = new ArrayList<>();
        this.activeLoans = new HashMap<>();
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<String> getBorrowingHistory() { return borrowingHistory; }
    public Map<String, LocalDate> getActiveLoans() { return activeLoans; }

    public void recordBorrow(String itemId) {
        borrowingHistory.add(itemId);
        activeLoans.put(itemId, LocalDate.now().plusDays(LOAN_PERIOD_DAYS));
    }

    public void recordReturn(String itemId) {
        activeLoans.remove(itemId);
    }

    public boolean hasOverdueItems() {
        LocalDate today = LocalDate.now();
        for (LocalDate due : activeLoans.values()) {
            if (due.isBefore(today)) return true;
        }
        return false;
    }

    public int countOverdueItems() {
        LocalDate today = LocalDate.now();
        int count = 0;
        for (LocalDate due : activeLoans.values()) {
            if (due.isBefore(today)) count++;
        }
        return count;
    }

    /**
     * Recursively computes the total overdue fine across every active loan.
     * Recursion requirement: recursive overdue charge computation.
     */
    public double computeOverdueCharge() {
        List<LocalDate> dueDates = new ArrayList<>(activeLoans.values());
        return computeOverdueChargeRecursive(dueDates, 0);
    }

    private double computeOverdueChargeRecursive(List<LocalDate> dueDates, int index) {
        if (index >= dueDates.size()) {
            return 0.0; // base case
        }
        LocalDate due = dueDates.get(index);
        long overdueDays = java.time.temporal.ChronoUnit.DAYS.between(due, LocalDate.now());
        double charge = overdueDays > 0 ? overdueDays * FINE_PER_DAY : 0.0;
        return charge + computeOverdueChargeRecursive(dueDates, index + 1); // recursive case
    }

    public String toJsonLine() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"userId\":\"").append(escape(userId)).append("\",");
        sb.append("\"name\":\"").append(escape(name)).append("\",");
        sb.append("\"history\":[");
        for (int i = 0; i < borrowingHistory.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escape(borrowingHistory.get(i))).append("\"");
        }
        sb.append("],");
        sb.append("\"activeLoans\":{");
        int i = 0;
        for (Map.Entry<String, LocalDate> e : activeLoans.entrySet()) {
            if (i++ > 0) sb.append(",");
            sb.append("\"").append(escape(e.getKey())).append("\":\"").append(e.getValue()).append("\"");
        }
        sb.append("}");
        sb.append("}");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public String toString() {
        return name + " (" + userId + ")";
    }
}
