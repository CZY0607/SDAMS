package sdams.attendanceofficer;

import sdams.student.User;

public class AttendanceOfficer extends User {

    public AttendanceOfficer(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
        if (!userID.startsWith("T")) {
            throw new IllegalArgumentException("Attendance Officer ID must start with T, for example T001.");
        }
    }

    @Override
    public String getRole() {
        return "Attendance Officer";
    }
}
