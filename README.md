# Library Management System (Java + JDBC + SQL)

A console application that manages books, members and loans, backed by an SQLite database.
It is a good practice project for **core Java, OOP, JDBC and SQL** (basic to intermediate).

## Requirements
- **JDK 17 or newer** (`java -version` and `javac -version` should both work)
- Nothing else. The SQLite JDBC driver is included in `lib/`, and the database file is created automatically.

## Run it
```
Linux / macOS :  ./run.sh
Windows       :  run.bat
Demo mode     :  ./run.sh --demo      (runs a scripted walkthrough, no typing needed)
```
Run from the project root folder, because the program reads `sql/schema.sql`.
To reset the data, delete `library.db`.

### Run from an IDE (IntelliJ / Eclipse / VS Code)
1. Open the folder as a project, mark `src` as the sources root.
2. Add `lib/sqlite-jdbc-3.46.1.3.jar` to the project libraries.
3. Run `com.library.Main` with the **working directory set to the project root**.

## Features
- Add, search, list and delete books
- Add and list members (email validation)
- Issue and return books (14-day loan, fine of 2.00 per late day)
- Rule: a member can hold at most 3 books at once
- Reports: active loans, overdue loans, member history, most borrowed books

## Project structure
```
sql/schema.sql        tables, constraints, indexes, a view
sql/sample_data.sql   starter books and members
sql/queries.sql       extra SQL practice queries (JOIN, GROUP BY, HAVING...)
src/com/library/
  Main.java           entry point (+ --demo mode)
  model/              Book, Member, Loan (plain Java classes)
  db/                 DatabaseConnection (connect + run SQL scripts)
  dao/                BookDAO, MemberDAO, LoanDAO (all JDBC / SQL code)
  service/            LibraryService (business rules)
  ui/                 ConsoleMenu (menu and input handling)
```

## Concepts you will practise
| Area | Where to look |
|------|---------------|
| PreparedStatement (prevents SQL injection) | all DAO classes |
| Transactions (commit / rollback) | `LoanDAO.issueBook`, `returnBook` |
| try-with-resources | everywhere a Connection is opened |
| Layered design (UI → Service → DAO → DB) | package layout |
| Constraints: PK, FK, UNIQUE, CHECK, DEFAULT | `sql/schema.sql` |
| JOINs, GROUP BY, views, indexes | `schema.sql`, `LoanDAO`, `queries.sql` |

## Ideas to extend it
1. Add a `staff` table and a login screen.
2. Add book reservations when no copies are available.
3. Export the overdue report to CSV.
4. Switch to MySQL or PostgreSQL (change the JDBC URL and driver jar).
5. Replace the console menu with a JavaFX or Swing UI.
6. Add JUnit tests for `LibraryService`.
