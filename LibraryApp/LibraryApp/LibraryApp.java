import java.sql.*;
import java.util.Scanner;

public class LibraryApp {
    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root"; 
    static final String PASS = "7093454075"; // 

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            while (true) {
                System.out.println("\n===== Library Menu =====");
                System.out.println("1. Add Book");
                System.out.println("2. Delete Book");
                System.out.println("3. Search Book");
                System.out.println("4. View All Books");
                System.out.println("5. Issue Book");
                System.out.println("6. Return Book");
                System.out.println("7. Check Book Availability");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1 -> addBook(scanner, conn);
                    case 2 -> deleteBook(scanner, conn);
                    case 3 -> searchBook(scanner, conn);
                    case 4 -> viewAllBooks(conn);
                    case 5 -> issueBook(scanner, conn);
                    case 6 -> returnBook(scanner, conn);
                    case 7 -> checkAvailability(scanner, conn);
                    case 8 -> {
                        conn.close();
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void addBook(Scanner scanner, Connection conn) throws SQLException {
        System.out.print("Enter Book ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine();

        String query = "INSERT INTO books (id, title, author) VALUES (?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, id);
        stmt.setString(2, title);
        stmt.setString(3, author);
        stmt.executeUpdate();
        System.out.println("✅ Book added.");
    }

    static void deleteBook(Scanner scanner, Connection conn) throws SQLException {
        System.out.print("Enter Book ID to delete: ");
        String id = scanner.nextLine();

        String query = "DELETE FROM books WHERE id = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, id);
        int rows = stmt.executeUpdate();
        System.out.println(rows > 0 ? "✅ Book deleted." : "❌ Book not found.");
    }

    static void searchBook(Scanner scanner, Connection conn) throws SQLException {
        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();

        String query = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, "%" + keyword + "%");
        stmt.setString(2, "%" + keyword + "%");
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            System.out.println("ID: " + rs.getString("id") + ", Title: " + rs.getString("title") +
                    ", Author: " + rs.getString("author") + ", Issued: " + rs.getBoolean("isIssued"));
        }
    }

    static void viewAllBooks(Connection conn) throws SQLException {
        String query = "SELECT * FROM books";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(query);

        while (rs.next()) {
            System.out.println("ID: " + rs.getString("id") + ", Title: " + rs.getString("title") +
                    ", Author: " + rs.getString("author") + ", Issued: " + rs.getBoolean("isIssued"));
        }
    }

    static void issueBook(Scanner scanner, Connection conn) throws SQLException {
        System.out.print("Enter Book ID to issue: ");
        String bookId = scanner.nextLine();

        String checkQuery = "SELECT * FROM books WHERE id = ? AND isIssued = FALSE";
        PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
        checkStmt.setString(1, bookId);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            System.out.print("Enter Borrower's Name: ");
            String borrower = scanner.nextLine();

            String insertQuery = "INSERT INTO issued_books (book_id, borrower_name, issue_date) VALUES (?, ?, CURDATE())";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            insertStmt.setString(1, bookId);
            insertStmt.setString(2, borrower);
            insertStmt.executeUpdate();

            String updateQuery = "UPDATE books SET isIssued = TRUE WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setString(1, bookId);
            updateStmt.executeUpdate();

            System.out.println("✅ Book issued to " + borrower);
        } else {
            System.out.println("❌ Book not available or already issued.");
        }
    }

    static void returnBook(Scanner scanner, Connection conn) throws SQLException {
        System.out.print("Enter Book ID to return: ");
        String bookId = scanner.nextLine();

        String checkQuery = "SELECT * FROM issued_books WHERE book_id = ? AND return_date IS NULL";
        PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
        checkStmt.setString(1, bookId);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            String updateIssue = "UPDATE issued_books SET return_date = CURDATE() WHERE book_id = ? AND return_date IS NULL";
            PreparedStatement issueStmt = conn.prepareStatement(updateIssue);
            issueStmt.setString(1, bookId);
            issueStmt.executeUpdate();

            String updateBook = "UPDATE books SET isIssued = FALSE WHERE id = ?";
            PreparedStatement bookStmt = conn.prepareStatement(updateBook);
            bookStmt.setString(1, bookId);
            bookStmt.executeUpdate();

            System.out.println("✅ Book returned successfully.");
        } else {
            System.out.println("⚠️ This book is not currently issued.");
        }
    }

    static void checkAvailability(Scanner scanner, Connection conn) throws SQLException {
        System.out.print("Enter Book ID to check: ");
        String bookId = scanner.nextLine();

        String query = "SELECT title, isIssued FROM books WHERE id = ?";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, bookId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            String title = rs.getString("title");
            boolean isIssued = rs.getBoolean("isIssued");
            System.out.println("Book: " + title + " is " + (isIssued ? "❌ Taken" : "✅ Available"));
        } else {
            System.out.println("⚠️ Book not found.");
        }
    }
}
