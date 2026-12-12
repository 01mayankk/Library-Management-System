package com.library.dao;

import com.library.db.DatabaseConnection;
import com.library.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Data Access Object: all SQL for the books table lives here. */
public class BookDAO {

    public int addBook(String title, String author, String isbn, String category, int copies) throws SQLException {
        String sql = "INSERT INTO books (title, author, isbn, category, total_copies, available_copies) VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.setString(4, category);
            ps.setInt(5, copies);
            ps.setInt(6, copies);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Book> findAll() throws SQLException {
        return query("SELECT * FROM books ORDER BY title");
    }

    public List<Book> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR category LIKE ? ORDER BY title";
        String like = "%" + keyword + "%";
        return query(sql, like, like, like);
    }

    public Book findById(int id) throws SQLException {
        List<Book> list = query("SELECT * FROM books WHERE book_id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM books WHERE book_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Book> query(String sql, Object... params) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                            rs.getString("isbn"), rs.getString("category"),
                            rs.getInt("total_copies"), rs.getInt("available_copies")));
                }
            }
        }
        return books;
    }
}
