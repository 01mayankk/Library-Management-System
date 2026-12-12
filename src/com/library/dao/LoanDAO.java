package com.library.dao;

import com.library.db.DatabaseConnection;
import com.library.model.Loan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    private static final String LOAN_SELECT =
            "SELECT l.loan_id, b.title, m.name, l.issue_date, l.due_date, l.return_date, l.fine " +
            "FROM loans l JOIN books b ON b.book_id = l.book_id " +
            "JOIN members m ON m.member_id = l.member_id ";

    /** Issues a book inside ONE transaction: insert loan + decrement stock, or neither. */
    public int issueBook(int bookId, int memberId, int loanDays) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Atomic stock check + decrement (fails to update if no copies left)
                try (PreparedStatement dec = c.prepareStatement(
                        "UPDATE books SET available_copies = available_copies - 1 " +
                        "WHERE book_id = ? AND available_copies > 0")) {
                    dec.setInt(1, bookId);
                    if (dec.executeUpdate() == 0) {
                        throw new SQLException("No copies available (or book does not exist).");
                    }
                }
                int loanId;
                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO loans (book_id, member_id, due_date) VALUES (?, ?, date('now', ?))",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ins.setInt(1, bookId);
                    ins.setInt(2, memberId);
                    ins.setString(3, "+" + loanDays + " days");
                    ins.executeUpdate();
                    try (ResultSet keys = ins.getGeneratedKeys()) {
                        loanId = keys.next() ? keys.getInt(1) : -1;
                    }
                }
                c.commit();
                return loanId;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Returns a book: sets return_date, calculates the fine, restores stock. Returns the fine. */
    public double returnBook(int loanId, double finePerDay) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int bookId;
                int daysLate;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT book_id, MAX(0, CAST(julianday('now') - julianday(due_date) AS INTEGER)) AS late " +
                        "FROM loans WHERE loan_id = ? AND return_date IS NULL")) {
                    ps.setInt(1, loanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("No open loan with id " + loanId);
                        bookId = rs.getInt("book_id");
                        daysLate = rs.getInt("late");
                    }
                }
                double fine = daysLate * finePerDay;
                try (PreparedStatement upd = c.prepareStatement(
                        "UPDATE loans SET return_date = date('now'), fine = ? WHERE loan_id = ?")) {
                    upd.setDouble(1, fine);
                    upd.setInt(2, loanId);
                    upd.executeUpdate();
                }
                try (PreparedStatement inc = c.prepareStatement(
                        "UPDATE books SET available_copies = available_copies + 1 WHERE book_id = ?")) {
                    inc.setInt(1, bookId);
                    inc.executeUpdate();
                }
                c.commit();
                return fine;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Loan> findActive() throws SQLException {
        return query(LOAN_SELECT + "WHERE l.return_date IS NULL ORDER BY l.due_date");
    }

    public List<Loan> findOverdue() throws SQLException {
        return query(LOAN_SELECT + "WHERE l.return_date IS NULL AND l.due_date < date('now') ORDER BY l.due_date");
    }

    public List<Loan> findByMember(int memberId) throws SQLException {
        return query(LOAN_SELECT + "WHERE l.member_id = ? ORDER BY l.issue_date DESC", memberId);
    }

    /** Report: top borrowed books (GROUP BY + JOIN). Returns "title | count" lines. */
    public List<String> topBorrowedBooks(int limit) throws SQLException {
        String sql = "SELECT b.title, COUNT(l.loan_id) AS cnt FROM books b " +
                     "JOIN loans l ON l.book_id = b.book_id GROUP BY b.book_id " +
                     "ORDER BY cnt DESC, b.title LIMIT ?";
        List<String> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(String.format("%-35s %d time(s)", rs.getString(1), rs.getInt(2)));
            }
        }
        return out;
    }

    /** Test helper: moves a loan's due date into the past so the fine logic can be demonstrated. */
    public void backdateDueDate(int loanId, int daysAgo) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE loans SET due_date = date('now', ?) WHERE loan_id = ?")) {
            ps.setString(1, "-" + daysAgo + " days");
            ps.setInt(2, loanId);
            ps.executeUpdate();
        }
    }

    private List<Loan> query(String sql, Object... params) throws SQLException {
        List<Loan> loans = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(new Loan(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5), rs.getString(6), rs.getDouble(7)));
                }
            }
        }
        return loans;
    }
}
