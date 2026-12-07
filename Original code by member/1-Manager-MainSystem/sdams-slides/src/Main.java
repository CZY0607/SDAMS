public class Main {

    public static void main(String[] args) {
        UserService userService = new UserService();
        if (userService.viewUsersByRole("").size() == 0) {
            userService.addUser(new Manager("M001", "Default Manager", "012-3456789", "manager123"));
        }
        AuthenticationService auth = new AuthenticationService(userService);
        LoginFrame login = new LoginFrame(auth);
    }
}
