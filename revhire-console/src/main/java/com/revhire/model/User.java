package com.revhire.model;

public class User {
    private final long userId;
    private final Role role;
    private final String fullName;
    private final String email;
    private final String phone;
    private final boolean locked;

    public User(long userId, Role role, String fullName, String email, String phone, boolean locked) {
        this.userId = userId;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.locked = locked;
    }

    public long getUserId() { return userId; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isLocked() { return locked; }
}
