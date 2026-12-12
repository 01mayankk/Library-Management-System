package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.LoanDAO;
import com.library.dao.MemberDAO;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;

import java.sql.SQLException;
import java.util.List;

/** Business rules sit here, between the UI and the DAOs. */
public class LibraryService {

    public static final int LOAN_DAYS = 14;
    public static final double FINE_PER_DAY = 2.00;
    public static final int MAX_ACTIVE_LOANS_PER_MEMBER = 3;

    private final BookDAO bookDAO = new BookDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    // ---- Books ----
    public int addBook(String title, String author, String isbn, String category, int copies) throws SQLException {
        if (title.isBlank() || author.isBlank() || isbn.isBlank()) {
            throw new IllegalArgumentException("Title, author and ISBN are required.");
        }
        if (copies < 1) throw new IllegalArgumentException("Copies must be at least 1.");
        return bookDAO.addBook(title.trim(), author.trim(), isbn.trim(),
                category.isBlank() ? "General" : category.trim(), copies);
    }

    public List<Book> listBooks() throws SQLException { return bookDAO.findAll(); }
    public List<Book> searchBooks(String keyword) throws SQLException { return bookDAO.search(keyword); }
    public boolean deleteBook(int id) throws SQLException { return bookDAO.delete(id); }

    // ---- Members ----
    public int addMember(String name, String email, String phone) throws SQLException {
        if (name.isBlank()) throw new IllegalArgumentException("Name is required.");
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        return memberDAO.addMember(name.trim(), email.trim(), phone.isBlank() ? null : phone.trim());
    }

    public List<Member> listMembers() throws SQLException { return memberDAO.findAll(); }

    // ---- Loans ----
    public int issueBook(int bookId, int memberId) throws SQLException {
        if (!memberDAO.exists(memberId)) throw new IllegalArgumentException("Member " + memberId + " not found.");
        if (bookDAO.findById(bookId) == null) throw new IllegalArgumentException("Book " + bookId + " not found.");

        long active = loanDAO.findByMember(memberId).stream().filter(l -> l.getReturnDate() == null).count();
        if (active >= MAX_ACTIVE_LOANS_PER_MEMBER) {
            throw new IllegalStateException("Member already has " + active + " books out (limit "
                    + MAX_ACTIVE_LOANS_PER_MEMBER + ").");
        }
        return loanDAO.issueBook(bookId, memberId, LOAN_DAYS);
    }

    public double returnBook(int loanId) throws SQLException {
        return loanDAO.returnBook(loanId, FINE_PER_DAY);
    }

    public List<Loan> activeLoans() throws SQLException { return loanDAO.findActive(); }
    public List<Loan> overdueLoans() throws SQLException { return loanDAO.findOverdue(); }
    public List<Loan> memberHistory(int memberId) throws SQLException { return loanDAO.findByMember(memberId); }
    public List<String> topBooks() throws SQLException { return loanDAO.topBorrowedBooks(5); }

    /** Used by the demo to simulate a late return. */
    public void backdate(int loanId, int daysAgo) throws SQLException { loanDAO.backdateDueDate(loanId, daysAgo); }
}
