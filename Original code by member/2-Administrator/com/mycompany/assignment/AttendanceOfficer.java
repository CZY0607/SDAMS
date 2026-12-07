package com.mycompany.assignment;

public class AttendanceOfficer extends User {

    public AttendanceOfficer(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
    }

    @Override
    public String getRole() {
        return User.ATTENDANCE_OFFICER;
    }
}
