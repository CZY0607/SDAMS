package sdams.administrator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import sdams.attendanceofficer.AttendanceOfficer;
import sdams.facilities.FacilitiesOfficer;
import sdams.instructor.Instructor;
import sdams.manager.Manager;
import sdams.student.Student;
import sdams.student.User;

public class UserService {

    private ArrayList<User> users = new ArrayList<User>();

    public UserService() throws IOException {
        try {
            BufferedReader read = new BufferedReader(new FileReader(new File("data", "users.txt")));
            String line;
            while ((line = read.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                User u = createUser(p[0], p[1], p[2], p[3], p[4]);
                // 6th part = extra data (student status or instructor specializations)
                String extra = "";
                if (p.length > 5) {
                    extra = p[5];
                }
                loadExtraData(u, extra);
                users.add(u);
            }
            read.close();
        } catch (FileNotFoundException ex) {
            users.add(new Manager("M001", "Manager", "0123456789", "manager123"));
            users.add(new Administrator("A001", "Administrator", "0129876543", "admin123"));
            saveUsers();
        }
    }

    public void addUser(User user) throws IOException {
        users.add(user);
        saveUsers();
    }

    public void updateUser(User user) throws IOException {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getID().equals(user.getID())) {
                users.set(i, user);
            }
        }
        saveUsers();
    }

    public void deleteUser(String userID) throws IOException {
        users.remove(findById(userID));
        saveUsers();
    }

    public ArrayList<User> searchUser(String keyword) {
        String k = keyword.trim().toLowerCase();
        ArrayList<User> result = new ArrayList<User>();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getID().toLowerCase().contains(k) || u.getName().toLowerCase().contains(k)
                    || u.getContact().contains(k) || u.getRole().toLowerCase().contains(k)) {
                result.add(u);
            }
        }
        return result;
    }

    public ArrayList<User> viewUsersByRole(String role) {
        ArrayList<User> result = new ArrayList<User>();
        for (int i = 0; i < users.size(); i++) {
            if (role.equals("ALL") || users.get(i).getRole().equals(role)) {
                result.add(users.get(i));
            }
        }
        return result;
    }

    public String generateStaffReport(String role, String name) {
        String[] staffRoles = {"Administrator", "Instructor", "Facilities Officer", "Attendance Officer"};
        String report = "";
        for (int i = 0; i < staffRoles.length; i++) {
            if (role.equals("ALL") || role.equals(staffRoles[i])) {
                int count = 0;
                ArrayList<User> list = viewUsersByRole(staffRoles[i]);
                for (int j = 0; j < list.size(); j++) {
                    if (list.get(j).getName().toLowerCase().contains(name.trim().toLowerCase())) {
                        report += list.get(j).getID() + "  " + list.get(j).getName() + "  " + list.get(j).getContact() + "\n";
                        count++;
                    }
                }
                report += "Total " + staffRoles[i] + ": " + count + "\n\n";
            }
        }
        return report;
    }

    public User findById(String userID) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getID().equals(userID)) {
                return users.get(i);
            }
        }
        return null;
    }

    public String generateNextId(String role) {
        // one capital letter + 3 digits, the letter matches what each role class checks
        String prefix = "";
        if (role.equals("Manager")) {
            prefix = "M";
        } else if (role.equals("Administrator")) {
            prefix = "A";
        } else if (role.equals("Instructor")) {
            prefix = "I";
        } else if (role.equals("Student")) {
            prefix = "S";
        } else if (role.equals("Facilities Officer")) {
            prefix = "F";
        } else if (role.equals("Attendance Officer")) {
            prefix = "T";
        }
        int max = 0;
        for (int i = 0; i < users.size(); i++) {
            String id = users.get(i).getID();
            if (id.startsWith(prefix)) {
                int n = Integer.parseInt(id.substring(1));
                if (n > max) {
                    max = n;
                }
            }
        }
        // add zeros in front until there are 3 digits
        String number = String.valueOf(max + 1);
        while (number.length() < 3) {
            number = "0" + number;
        }
        return prefix + number;
    }

    public User createUser(String role, String id, String name, String contact, String password) {
        if (role.equals("Manager")) {
            return new Manager(id, name, contact, password);
        } else if (role.equals("Administrator")) {
            return new Administrator(id, name, contact, password);
        } else if (role.equals("Instructor")) {
            return new Instructor(id, name, contact, password);
        } else if (role.equals("Student")) {
            // a new student starts as Active
            return new Student(id, name, contact, password, "Active");
        } else if (role.equals("Facilities Officer")) {
            return new FacilitiesOfficer(id, name, contact, password);
        } else {
            return new AttendanceOfficer(id, name, contact, password);
        }
    }

    // Put the saved extra data back into the user after loading users.txt
    private void loadExtraData(User u, String extra) {
        if (u instanceof Student) {
            String status = extra.trim();
            if (status.equalsIgnoreCase("Inactive")) {
                status = "Inactive";
            } else {
                // empty or "ACTIVE" or "Active" all become Active
                status = "Active";
            }
            ((Student) u).updateEnrollmentStatus(status);
        } else if (u instanceof Instructor) {
            String[] specs = extra.split(";");
            for (int i = 0; i < specs.length; i++) {
                if (!specs[i].trim().isEmpty()) {
                    try {
                        ((Instructor) u).addSpecialization(specs[i]);
                    } catch (IllegalArgumentException ex) {
                        // skip a specialization that is not valid
                    }
                }
            }
        }
    }

    // Turn the extra data of a user into text for users.txt
    private String getExtraText(User u) {
        String extra = "";
        if (u instanceof Student) {
            extra = ((Student) u).getEnrollmentStatus();
        } else if (u instanceof Instructor) {
            extra = ((Instructor) u).getExtraData();
        }
        return extra;
    }

    private void saveUsers() throws IOException {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        PrintWriter write = new PrintWriter(new FileWriter(new File(dir, "users.txt")));
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            write.println(u.getRole() + "|" + u.getID() + "|" + u.getName() + "|" + u.getContact()
                    + "|" + u.getPassword() + "|" + getExtraText(u));
        }
        write.close();
    }
}
