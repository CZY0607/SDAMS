public class Roles {

    public static final String MANAGER = "MANAGER";
    public static final String ADMINISTRATOR = "ADMINISTRATOR";
    public static final String STUDENT = "STUDENT";
    public static final String INSTRUCTOR = "INSTRUCTOR";
    public static final String FACILITIES_OFFICER = "FACILITIES_OFFICER";
    public static final String ATTENDANCE_OFFICER = "ATTENDANCE_OFFICER";

    public static final String[] STAFF_ROLES = {MANAGER, ADMINISTRATOR, INSTRUCTOR, FACILITIES_OFFICER, ATTENDANCE_OFFICER};

    public static boolean isStaff(String role) {
        for (int i = 0; i < STAFF_ROLES.length; i++) {
            if (STAFF_ROLES[i].equals(role)) {
                return true;
            }
        }
        return false;
    }

    public static String label(String role) {
        if (role.equals(MANAGER)) {
            return "Manager";
        } else if (role.equals(ADMINISTRATOR)) {
            return "Administrator";
        } else if (role.equals(STUDENT)) {
            return "Student";
        } else if (role.equals(INSTRUCTOR)) {
            return "Instructor";
        } else if (role.equals(FACILITIES_OFFICER)) {
            return "Facilities Officer";
        } else if (role.equals(ATTENDANCE_OFFICER)) {
            return "Attendance Officer";
        }
        return role;
    }
}
