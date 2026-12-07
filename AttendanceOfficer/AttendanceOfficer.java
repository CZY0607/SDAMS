package sdams.attendanceofficer;

import sdams.general.Roles;
import sdams.general.User;

public class AttendanceOfficer extends User {

    public AttendanceOfficer(String userID, String name, String contactNum, String passwordHash) {
        super(userID, name, contactNum, passwordHash);
    }

    // getRole() is abstract in User, so every type of user must say what role it is
    @Override
    public String getRole() {
        return Roles.ATTENDANCE_OFFICER;
    }
}
