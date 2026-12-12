-- Sample data (only inserted when the books table is empty)
INSERT INTO books (title, author, isbn, category, total_copies, available_copies) VALUES
 ('Clean Code',                    'Robert C. Martin', '9780132350884', 'Programming', 3, 3),
 ('Effective Java',                'Joshua Bloch',     '9780134685991', 'Programming', 2, 2),
 ('Head First SQL',                'Lynn Beighley',    '9780596526849', 'Databases',   2, 2),
 ('Database System Concepts',      'Abraham Silberschatz', '9780078022159', 'Databases', 1, 1),
 ('The Pragmatic Programmer',      'Andrew Hunt',      '9780135957059', 'Programming', 2, 2),
 ('Wings of Fire',                 'A.P.J. Abdul Kalam','9788173711466', 'Biography',  4, 4),
 ('The Discovery of India',        'Jawaharlal Nehru', '9780143031031', 'History',     2, 2);

INSERT INTO members (name, email, phone) VALUES
 ('Aarav Sharma', 'aarav@example.com', '9876500001'),
 ('Simran Kaur',   'simran@example.com', '9876500002'),
 ('Rohan Verma',   'rohan@example.com', '9876500003');
