package sdams.login;

import sdams.student.User;
import sdams.administrator.UserService;

public class AuthenticationService {

    private User currentUser;
    private UserService userService;

    public AuthenticationService(UserService userService) {
        this.userService = userService;
        this.currentUser = null;
    }

    public User login(String userID, String password) {
        User user = userService.findById(userID);
        if (user == null || !user.verifyPassword(password)) {
            throw new IllegalArgumentException("Incorrect user ID or password");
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

    public UserService getUserService() {
        return userService;
    }

    public boolean hasAccess(User user, String function) {
    if (user == null || function == null) {
        return false;
    }

    String role = user.getRole();
    if (role.equalsIgnoreCase("MANAGER")) {
        return function.equals("MANAGE_ADMINISTRATORS")
                || function.equals("STAFF_REPORT")
                || function.equals("REVENUE_REPORT");
    } else if (role.equalsIgnoreCase("ADMINISTRATOR")) {
        return function.equals("MANAGE_STAFF")
                || function.equals("MANAGE_STUDENTS")
                || function.equals("VIEW_PAYMENT_RECORDS");
    } else if (role.equalsIgnoreCase("STUDENT")) {
        return function.equals("MANAGE_BOOKINGS")
                || function.equals("MAKE_PAYMENT")
                || function.equals("VIEW_PAYMENT_HISTORY")
                || function.equals("RATE_INSTRUCTOR");
    } else if (role.equalsIgnoreCase("INSTRUCTOR")) {
        return function.equals("MANAGE_CLASSES")
                || function.equals("REPORT_FACILITY_PROBLEM")
                || function.equals("VIEW_RATINGS");
    } else if (role.equalsIgnoreCase("Facilities Officer")) {
        return function.equals("MANAGE_EQUIPMENT")
                || function.equals("MANAGE_FACILITY_PROBLEMS")
                || function.equals("EQUIPMENT_STOCK_REPORT");
    } else if (role.equalsIgnoreCase("Attendance Officer")) {
        return function.equals("RECORD_ATTENDANCE")
                || function.equals("MANAGE_ATTENDANCE")
                || function.equals("ATTENDANCE_SUMMARY");
    }

    return false;
    }
}
