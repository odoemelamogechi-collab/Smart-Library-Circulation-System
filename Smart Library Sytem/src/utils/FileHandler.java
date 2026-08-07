package utils;

import model.Book;
import model.Journal;
import model.LibraryDatabase;
import model.LibraryItem;
import model.Magazine;
import model.UserAccount;

import java.io.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Persists the library catalogue and user accounts to plain-text JSON-lines files
 * (one JSON object per line) and reloads them on startup.
 */
public class FileHandler {

    public static final String DEFAULT_ITEMS_FILE = "data/items.json";
    public static final String DEFAULT_USERS_FILE = "data/users.json";

    // ---------- Saving ----------

    public static void saveItems(LibraryDatabase db, String path) throws IOException {
        new File(path).getParentFile().mkdirs();
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            for (LibraryItem item : db.getItems()) {
                out.println(item.toJsonLine());
            }
        }
    }

    public static void saveUsers(LibraryDatabase db, String path) throws IOException {
        new File(path).getParentFile().mkdirs();
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            for (UserAccount u : db.getUsers().values()) {
                out.println(u.toJsonLine());
            }
        }
    }

    public static void saveAll(LibraryDatabase db) throws IOException {
        saveItems(db, DEFAULT_ITEMS_FILE);
        saveUsers(db, DEFAULT_USERS_FILE);
    }

    // ---------- Loading ----------

    @SuppressWarnings("unchecked")
    public static void loadItems(LibraryDatabase db, String path) throws IOException {
        File f = new File(path);
        if (!f.exists()) return;
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Map<String, Object> obj = (Map<String, Object>) SimpleJsonParser.parse(line);
                LibraryItem item = itemFromJson(obj);
                if (item != null) db.addItem(item);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadUsers(LibraryDatabase db, String path) throws IOException {
        File f = new File(path);
        if (!f.exists()) return;
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Map<String, Object> obj = (Map<String, Object>) SimpleJsonParser.parse(line);
                UserAccount user = userFromJson(obj);
                if (user != null) db.addUser(user);
            }
        }
    }

    public static void loadAll(LibraryDatabase db) throws IOException {
        loadItems(db, DEFAULT_ITEMS_FILE);
        loadUsers(db, DEFAULT_USERS_FILE);
    }

    // ---------- Reconstruction helpers ----------

    private static LibraryItem itemFromJson(Map<String, Object> o) {
        String type = str(o.get("type"));
        String id = str(o.get("id"));
        String title = str(o.get("title"));
        String author = str(o.get("author"));
        int year = num(o.get("year"));
        boolean borrowed = Boolean.TRUE.equals(o.get("borrowed"));
        int accessCount = num(o.get("accessCount"));

        LibraryItem item;
        switch (type) {
            case "Book":
                item = new Book(id, title, author, year, str(o.get("isbn")));
                break;
            case "Magazine":
                item = new Magazine(id, title, author, year, num(o.get("issueNumber")));
                break;
            case "Journal":
                item = new Journal(id, title, author, year, str(o.get("field")), str(o.get("volume")));
                break;
            default:
                return null;
        }
        item.setBorrowed(borrowed);
        for (int i = 0; i < accessCount; i++) item.incrementAccessCount();
        return item;
    }

    @SuppressWarnings("unchecked")
    private static UserAccount userFromJson(Map<String, Object> o) {
        String userId = str(o.get("userId"));
        String name = str(o.get("name"));
        UserAccount user = new UserAccount(userId, name);

        List<Object> history = (List<Object>) o.get("history");
        if (history != null) {
            for (Object h : history) user.getBorrowingHistory().add((String) h);
        }
        Map<String, Object> loans = (Map<String, Object>) o.get("activeLoans");
        if (loans != null) {
            for (Map.Entry<String, Object> e : loans.entrySet()) {
                user.getActiveLoans().put(e.getKey(), LocalDate.parse((String) e.getValue()));
            }
        }
        return user;
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private static int num(Object o) { return o == null ? 0 : (int) Math.round((Double) o); }

    // ---------- Simple text report export (used by the "export" file chooser) ----------

    public static void exportTextReport(String content, String path) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.print(content);
        }
    }
}
