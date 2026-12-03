package sdams.attendanceofficer;

import sdams.general.Roles;
import sdams.general.User;

/**
 * Class diagram: AttendanceOfficer - a User who records and manages class attendance.
 * Inherits every account field and method from User and only supplies its role.
 */
public class AttendanceOfficer extends User {

    public AttendanceOfficer(String userID, String name, String contactNum, String passwordHash) {
        super(userID, name, contactNum, passwordHash);
        if (userID == null || !userID.matches("T\\d{3}")) {
            throw new IllegalArgumentException("Attendance Officer ID must follow the format T001.");
        }
    }

    // UML: method overriding (polymorphism through User.getRole())
    @Override
    public String getRole() {
        return Roles.ATTENDANCE_OFFICER;
    }
}
