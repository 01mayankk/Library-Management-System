package com.library;

import com.library.db.DatabaseConnection;
import com.library.service.LibraryService;
import com.library.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) throws Exception {
        DatabaseConnection.initialize();

        if (args.length > 0 && args[0].equals("--demo")) {
            runDemo();
        } else {
            new ConsoleMenu().run();
        }
    }

    /** Non-interactive walkthrough that exercises every layer. */
    private static void runDemo() throws Exception {
        LibraryService s = new LibraryService();

        System.out.println("--- Books ---");
        s.listBooks().forEach(System.out::println);

        System.out.println("\n--- Issue 'Clean Code' (1) to Aarav (1) ---");
        int loan1 = s.issueBook(1, 1);
        System.out.println("Loan ID " + loan1);

        System.out.println("\n--- Issue 'Wings of Fire' (6) to Simran (2) and make it 5 days late ---");
        int loan2 = s.issueBook(6, 2);
        s.backdate(loan2, 5);

        System.out.println("\n--- Active loans ---");
        s.activeLoans().forEach(System.out::println);

        System.out.println("\n--- Overdue loans ---");
        s.overdueLoans().forEach(System.out::println);

        System.out.println("\n--- Return both ---");
        System.out.printf("Loan %d fine: %.2f%n", loan1, s.returnBook(loan1));
        System.out.printf("Loan %d fine: %.2f%n", loan2, s.returnBook(loan2));

        System.out.println("\n--- Search 'sql' ---");
        s.searchBooks("sql").forEach(System.out::println);

        System.out.println("\n--- Most borrowed ---");
        s.topBooks().forEach(System.out::println);

        System.out.println("\n--- Rule check: limit of 3 active loans ---");
        s.issueBook(2, 3); s.issueBook(3, 3); s.issueBook(5, 3);
        try { s.issueBook(7, 3); } catch (IllegalStateException e) { System.out.println("Blocked: " + e.getMessage()); }
    }
}
