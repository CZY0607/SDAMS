package com.mycompany.assignment;

public class FacilitiesOfficer extends User {

    public FacilitiesOfficer(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
    }

    @Override
    public String getRole() {
        return User.FACILITIES_OFFICER;
    }
}
