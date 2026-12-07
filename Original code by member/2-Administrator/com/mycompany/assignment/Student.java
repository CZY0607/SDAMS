package com.mycompany.assignment;

public class Student extends User {

    private String enrollmentStatus = "ACTIVE";

    public Student(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
    }

    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }

    public void updateEnrollmentStatus(String status) {
        this.enrollmentStatus = status;
    }

    @Override
    public String getRole() {
        return User.STUDENT;
    }

    @Override
    public String getExtraData() {
        return enrollmentStatus;
    }

    @Override
    public void setExtraData(String data) {
        enrollmentStatus = data;
    }
}
