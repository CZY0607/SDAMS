package com.mycompany.assignment;

public abstract class User {

    public static final String MANAGER = "MANAGER";
    public static final String ADMINISTRATOR = "ADMINISTRATOR";
    public static final String INSTRUCTOR = "INSTRUCTOR";
    public static final String STUDENT = "STUDENT";
    public static final String FACILITIES_OFFICER = "FACILITIES_OFFICER";
    public static final String ATTENDANCE_OFFICER = "ATTENDANCE_OFFICER";

    private String userID;
    private String name;
    private String contactNum;
    private String password;

    public User(String userID, String name, String contactNum, String password) {
        this.userID = userID;
        setName(name);
        setContact(contactNum);
        setPassword(password);
    }

    public String getID() {
        return userID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name.trim().isEmpty() || name.contains("|")) {
            throw new IllegalArgumentException("Invalid name!");
        }
        this.name = name.trim();
    }

    public String getContact() {
        return contactNum;
    }

    public void setContact(String contact) {
        if (contact.length() < 10 || contact.length() > 11) {
            throw new IllegalArgumentException("Contact must be 10 or 11 digits!");
        }
        for (int i = 0; i < contact.length(); i++) {
            if (!Character.isDigit(contact.charAt(i))) {
                throw new IllegalArgumentException("Contact must be digits only!");
            }
        }
        this.contactNum = contact;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password.length() < 6 || password.contains("|")) {
            throw new IllegalArgumentException("Password must be at least 6 characters!");
        }
        this.password = password;
    }

    public abstract String getRole();

    public String getExtraData() {
        return "";
    }

    public void setExtraData(String data) {
    }

    protected boolean verifyPassword(String password) {
        return this.password.equals(password);
    }

    protected boolean changePassword(String oldPwd, String newPwd) {
        if (!verifyPassword(oldPwd)) {
            return false;
        }
        setPassword(newPwd);
        return true;
    }
}
