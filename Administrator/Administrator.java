package com.mycompany.assignment;

public class Administrator extends User {

    public Administrator(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
    }

    @Override
    public String getRole() {
        return User.ADMINISTRATOR;
    }
}
