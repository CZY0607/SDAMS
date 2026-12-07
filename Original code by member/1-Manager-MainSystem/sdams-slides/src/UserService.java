import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.StringTokenizer;

public class UserService {

    private static final String FILE_NAME = "users.txt";

    private ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<User>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return users;
        }
        try {
            BufferedReader input = new BufferedReader(new FileReader(file));
            String line;
            while ((line = input.readLine()) != null) {
                if (line.trim().length() == 0) {
                    continue;
                }
                try {
                    StringTokenizer tokens = new StringTokenizer(line, "|");
                    String id = tokens.nextToken();
                    String name = tokens.nextToken();
                    String contact = tokens.nextToken();
                    String password = tokens.nextToken();
                    String role = tokens.nextToken();
                    String extra = "";
                    if (tokens.hasMoreTokens()) {
                        extra = tokens.nextToken();
                    }
                    users.add(createUser(id, name, contact, password, role, extra));
                } catch (Exception e) {
                    System.out.println("Skipped a bad line in " + FILE_NAME + ": " + line);
                }
            }
            input.close();
        } catch (IOException e) {
            throw new AppException("Cannot read " + FILE_NAME);
        }
        return users;
    }

    private User createUser(String id, String name, String contact, String password, String role, String extra) {
        if (role.equals(Roles.MANAGER)) {
            return new Manager(id, name, contact, password);
        } else if (role.equals(Roles.ADMINISTRATOR)) {
            return new Administrator(id, name, contact, password);
        }
        return new GenericUser(id, name, contact, password, role, extra);
    }

    private void saveUsers(ArrayList<User> users) {
        try {
            PrintWriter output = new PrintWriter(new FileWriter(FILE_NAME));
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                output.println(u.getID() + "|" + u.getName() + "|" + u.getContact() + "|"
                        + u.getPassword() + "|" + u.getRole() + "|" + u.getExtra());
            }
            output.close();
        } catch (IOException e) {
            throw new AppException("Cannot save " + FILE_NAME);
        }
    }

    private void validate(User user) {
        String id = user.getID();
        if (id.length() < 2 || id.length() > 20) {
            throw new AppException("User ID must be 2 to 20 characters");
        }
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '-' && c != '_') {
                throw new AppException("User ID can only contain letters, digits, - and _");
            }
        }
        if (user.getName().length() < 2 || user.getName().length() > 60 || user.getName().contains("|")) {
            throw new AppException("Name must be 2 to 60 characters and cannot contain |");
        }
        String contact = user.getContact();
        if (contact.length() < 7 || contact.length() > 20) {
            throw new AppException("Contact number must be 7 to 20 characters");
        }
        for (int i = 0; i < contact.length(); i++) {
            char c = contact.charAt(i);
            if (!Character.isDigit(c) && c != '+' && c != '-' && c != ' ') {
                throw new AppException("Contact number can only contain digits, +, - and spaces");
            }
        }
        if (user.getPassword().length() < 6 || user.getPassword().contains("|")) {
            throw new AppException("Password must be at least 6 characters and cannot contain |");
        }
    }

    public User findUser(String userID) {
        ArrayList<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getID().equalsIgnoreCase(userID.trim())) {
                return users.get(i);
            }
        }
        return null;
    }

    public void addUser(User user) {
        validate(user);
        if (findUser(user.getID()) != null) {
            throw new AppException("User ID " + user.getID() + " already exists");
        }
        ArrayList<User> users = loadUsers();
        users.add(user);
        saveUsers(users);
    }

    public ArrayList<User> searchUser(String keyword) {
        String key = keyword.trim().toLowerCase();
        ArrayList<User> users = loadUsers();
        ArrayList<User> found = new ArrayList<User>();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (key.length() == 0
                    || u.getID().toLowerCase().contains(key)
                    || u.getName().toLowerCase().contains(key)
                    || u.getContact().toLowerCase().contains(key)
                    || u.getRole().toLowerCase().contains(key)) {
                found.add(u);
            }
        }
        return found;
    }

    public void updateUser(User user) {
        validate(user);
        ArrayList<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getID().equals(user.getID())) {
                users.set(i, user);
                saveUsers(users);
                return;
            }
        }
        throw new AppException("User " + user.getID() + " was not found");
    }

    public void deleteUser(String userID) {
        ArrayList<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getID().equals(userID)) {
                users.remove(i);
                saveUsers(users);
                return;
            }
        }
        throw new AppException("User " + userID + " was not found");
    }

    public ArrayList<User> viewUsersByRole(String role) {
        ArrayList<User> users = loadUsers();
        ArrayList<User> found = new ArrayList<User>();
        for (int i = 0; i < users.size(); i++) {
            if (role.length() == 0 || users.get(i).getRole().equals(role)) {
                found.add(users.get(i));
            }
        }
        return found;
    }

    public String generateStaffReport(String role, String name) {
        if (role.length() > 0 && !Roles.isStaff(role)) {
            throw new AppException(role + " is not a staff role");
        }
        String keyword = name.trim().toLowerCase();
        ArrayList<User> users = loadUsers();

        String report = "STAFF REPORT\n";
        if (role.length() == 0) {
            report += "Role filter: All roles\n";
        } else {
            report += "Role filter: " + Roles.label(role) + "\n";
        }
        if (keyword.length() == 0) {
            report += "Name filter: None\n\n";
        } else {
            report += "Name filter: " + name.trim() + "\n\n";
        }
        report += TextUtil.pad("ID", 10) + TextUtil.pad("Name", 28) + TextUtil.pad("Role", 22) + "Contact\n";

        int total = 0;
        int[] roleCounts = new int[Roles.STAFF_ROLES.length];
        for (int r = 0; r < Roles.STAFF_ROLES.length; r++) {
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                boolean sameRole = u.getRole().equals(Roles.STAFF_ROLES[r]);
                boolean roleMatches = role.length() == 0 || u.getRole().equals(role);
                boolean nameMatches = keyword.length() == 0 || u.getName().toLowerCase().contains(keyword);
                if (sameRole && roleMatches && nameMatches) {
                    report += TextUtil.pad(u.getID(), 10) + TextUtil.pad(u.getName(), 28)
                            + TextUtil.pad(Roles.label(u.getRole()), 22) + u.getContact() + "\n";
                    total++;
                    roleCounts[r]++;
                }
            }
        }

        report += "\nTotal staff: " + total + "\n";
        for (int r = 0; r < roleCounts.length; r++) {
            if (roleCounts[r] > 0) {
                report += "  " + Roles.label(Roles.STAFF_ROLES[r]) + ": " + roleCounts[r] + "\n";
            }
        }
        return report;
    }
}
