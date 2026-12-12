-- Handy SQL practice queries for this database.
-- Run with:  sqlite3 library.db < sql/queries.sql   (if sqlite3 CLI is installed)

-- 1. All books with availability
SELECT title, author, available_copies || '/' || total_copies AS stock FROM books ORDER BY title;

-- 2. Books per category (GROUP BY + aggregate)
SELECT category, COUNT(*) AS titles, SUM(total_copies) AS copies
FROM books GROUP BY category ORDER BY copies DESC;

-- 3. Currently borrowed books (JOIN)
SELECT b.title, m.name, l.issue_date, l.due_date
FROM loans l JOIN books b ON b.book_id = l.book_id JOIN members m ON m.member_id = l.member_id
WHERE l.return_date IS NULL;

-- 4. Overdue loans (uses the view)
SELECT * FROM v_active_loans WHERE days_overdue > 0;

-- 5. Most popular books (subquery-free ranking)
SELECT b.title, COUNT(l.loan_id) AS times_borrowed
FROM books b LEFT JOIN loans l ON l.book_id = b.book_id
GROUP BY b.book_id ORDER BY times_borrowed DESC LIMIT 5;

-- 6. Members who have never borrowed (LEFT JOIN + NULL check)
SELECT m.name FROM members m LEFT JOIN loans l ON l.member_id = m.member_id
WHERE l.loan_id IS NULL;

-- 7. Total fines collected per member (HAVING)
SELECT m.name, SUM(l.fine) AS total_fine
FROM loans l JOIN members m ON m.member_id = l.member_id
GROUP BY m.member_id HAVING SUM(l.fine) > 0;
