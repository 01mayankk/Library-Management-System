package com.library.ui;

import com.library.service.LibraryService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private final LibraryService service = new LibraryService();
    private final Scanner in = new Scanner(System.in);

    public void run() {
        while (true) {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println(" 1. List all books");
            System.out.println(" 2. Search books");
            System.out.println(" 3. Add a book");
            System.out.println(" 4. Delete a book");
            System.out.println(" 5. List members");
            System.out.println(" 6. Add a member");
            System.out.println(" 7. Issue a book");
            System.out.println(" 8. Return a book");
            System.out.println(" 9. Active loans");
            System.out.println("10. Overdue loans");
            System.out.println("11. Member loan history");
            System.out.println("12. Report: most borrowed books");
            System.out.println(" 0. Exit");
            int choice = readInt("Choose: ");

            try {
                switch (choice) {
                    case 1  -> { header("ID   Title                          Author                 ISBN           Category     Avail"); service.listBooks().forEach(System.out::println); }
                    case 2  -> searchBooks();
                    case 3  -> addBook();
                    case 4  -> deleteBook();
                    case 5  -> { header("ID   Name                 Email                      Phone        Joined"); service.listMembers().forEach(System.out::println); }
                    case 6  -> addMember();
                    case 7  -> issueBook();
                    case 8  -> returnBook();
                    case 9  -> printLoans(service.activeLoans());
                    case 10 -> printLoans(service.overdueLoans());
                    case 11 -> printLoans(service.memberHistory(readInt("Member ID: ")));
                    case 12 -> service.topBooks().forEach(System.out::println);
                    case 0  -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("! " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("! Database error: " + friendly(e));
            }
        }
    }

    private void searchBooks() throws SQLException {
        String kw = readLine("Keyword (title/author/category): ");
        header("ID   Title                          Author                 ISBN           Category     Avail");
        var results = service.searchBooks(kw);
        if (results.isEmpty()) System.out.println("No matches.");
        results.forEach(System.out::println);
    }

    private void addBook() throws SQLException {
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        String isbn = readLine("ISBN: ");
        String category = readLine("Category (blank = General): ");
        int copies = readInt("Copies: ");
        System.out.println("Book added with ID " + service.addBook(title, author, isbn, category, copies));
    }

    private void deleteBook() throws SQLException {
        int id = readInt("Book ID to delete: ");
        System.out.println(service.deleteBook(id) ? "Deleted." : "No such book.");
    }

    private void addMember() throws SQLException {
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String phone = readLine("Phone (optional): ");
        System.out.println("Member added with ID " + service.addMember(name, email, phone));
    }

    private void issueBook() throws SQLException {
        int bookId = readInt("Book ID: ");
        int memberId = readInt("Member ID: ");
        int loanId = service.issueBook(bookId, memberId);
        System.out.println("Issued! Loan ID " + loanId + ", due in " + LibraryService.LOAN_DAYS + " days.");
    }

    private void returnBook() throws SQLException {
        double fine = service.returnBook(readInt("Loan ID: "));
        System.out.println(fine > 0 ? String.format("Returned late. Fine: %.2f", fine) : "Returned on time. No fine.");
    }

    private void printLoans(List<com.library.model.Loan> loans) {
        header("ID   Book                         Member           Issued      Due         Returned    Fine");
        if (loans.isEmpty()) System.out.println("(none)");
        loans.forEach(System.out::println);
    }

    // ---- helpers ----
    private void header(String h) { System.out.println("\n" + h + "\n" + "-".repeat(h.length())); }

    private String readLine(String prompt) { System.out.print(prompt); return in.nextLine(); }

    private int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt).trim()); }
            catch (NumberFormatException e) { System.out.println("Please enter a whole number."); }
        }
    }

    private String friendly(SQLException e) {
        String m = e.getMessage();
        if (m.contains("UNIQUE")) return "That value already exists (duplicate ISBN or email).";
        if (m.contains("FOREIGN KEY")) return "Cannot delete: this record is referenced by loan history.";
        return m;
    }
}
