package sdams.manager;

import sdams.student.User;

public class Manager extends User {

    public Manager(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
    }

    @Override
    public String getRole() {
        return "Manager";
    }
}
