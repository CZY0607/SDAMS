public class AuthenticationService {

    private User currentUser;
    private UserService userService;

    public AuthenticationService(UserService userService) {
        this.userService = userService;
        this.currentUser = null;
    }

    public User login(String userID, String password) {
        User user = userService.findUser(userID);
        if (user == null || !user.verifyPassword(password)) {
            throw new AppException("Incorrect user ID or password");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Boolean hasAccess(User user, String function) {
        if (user == null) {
            return false;
        }
        String role = user.getRole();
        if (role.equals(Roles.MANAGER)) {
            return function.equals("MANAGE_ADMINISTRATORS")
                    || function.equals("STAFF_REPORT")
                    || function.equals("REVENUE_REPORT");
        } else if (role.equals(Roles.ADMINISTRATOR)) {
            return function.equals("MANAGE_STAFF")
                    || function.equals("MANAGE_STUDENTS")
                    || function.equals("VIEW_PAYMENT_RECORDS");
        } else if (role.equals(Roles.STUDENT)) {
            return function.equals("MANAGE_BOOKINGS")
                    || function.equals("MAKE_PAYMENT")
                    || function.equals("VIEW_PAYMENT_HISTORY")
                    || function.equals("RATE_INSTRUCTOR");
        } else if (role.equals(Roles.INSTRUCTOR)) {
            return function.equals("MANAGE_CLASSES")
                    || function.equals("REPORT_FACILITY_PROBLEM")
                    || function.equals("VIEW_RATINGS");
        } else if (role.equals(Roles.FACILITIES_OFFICER)) {
            return function.equals("MANAGE_EQUIPMENT")
                    || function.equals("MANAGE_FACILITY_PROBLEMS")
                    || function.equals("EQUIPMENT_STOCK_REPORT");
        } else if (role.equals(Roles.ATTENDANCE_OFFICER)) {
            return function.equals("RECORD_ATTENDANCE")
                    || function.equals("MANAGE_ATTENDANCE")
                    || function.equals("ATTENDANCE_SUMMARY");
        }
        return false;
    }
}
