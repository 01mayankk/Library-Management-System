package com.library.model;

public class Member {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String joinedOn;

    public Member(int id, String name, String email, String phone, String joinedOn) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinedOn = joinedOn;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getJoinedOn() { return joinedOn; }

    @Override
    public String toString() {
        return String.format("%-4d %-20s %-26s %-12s %s",
                id, name, email, phone == null ? "-" : phone, joinedOn);
    }
}
