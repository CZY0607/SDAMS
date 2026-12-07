package sdams.attendanceofficer;

import sdams.student.User;

public class AttendanceOfficer extends User {

    public AttendanceOfficer(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
        // Attendance Officer IDs start with T, for example T001
        if (!userID.startsWith("T")) {
            throw new IllegalArgumentException("Attendance Officer ID must start with T, for example T001.");
        }
    }

    // getRole() is abstract in User, so every type of user must say what role it is
    @Override
    public String getRole() {
        return "Attendance Officer";
    }
}
