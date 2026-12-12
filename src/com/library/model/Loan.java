package com.library.model;

public class Loan {
    private int id;
    private String bookTitle;
    private String memberName;
    private String issueDate;
    private String dueDate;
    private String returnDate;
    private double fine;

    public Loan(int id, String bookTitle, String memberName, String issueDate,
                String dueDate, String returnDate, double fine) {
        this.id = id;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
    }

    public int getId() { return id; }
    public String getBookTitle() { return bookTitle; }
    public String getMemberName() { return memberName; }
    public String getIssueDate() { return issueDate; }
    public String getDueDate() { return dueDate; }
    public String getReturnDate() { return returnDate; }
    public double getFine() { return fine; }

    @Override
    public String toString() {
        return String.format("%-4d %-28s %-16s %-11s %-11s %-11s %.2f",
                id, bookTitle.length() > 28 ? bookTitle.substring(0, 27) + "…" : bookTitle,
                memberName, issueDate, dueDate,
                returnDate == null ? "-" : returnDate, fine);
    }
}
