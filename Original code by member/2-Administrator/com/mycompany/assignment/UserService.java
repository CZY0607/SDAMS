package com.mycompany.assignment;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class UserService {

    private ArrayList<User> users = new ArrayList<User>();

    public UserService() throws IOException {
        try {
            BufferedReader read = new BufferedReader(new FileReader("users.txt"));
            String line;
            while ((line = read.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                User u = createUser(p[0], p[1], p[2], p[3], p[4]);
                u.setExtraData(p[5]);
                users.add(u);
            }
            read.close();
        } catch (FileNotFoundException ex) {
            users.add(new Manager("MG001", "Manager", "0123456789", "manager123"));
            users.add(new Administrator("AD001", "Administrator", "0129876543", "admin123"));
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
        String[] staffRoles = {User.ADMINISTRATOR, User.INSTRUCTOR, User.FACILITIES_OFFICER, User.ATTENDANCE_OFFICER};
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
        String prefix = "";
        if (role.equals(User.MANAGER)) {
            prefix = "MG";
        } else if (role.equals(User.ADMINISTRATOR)) {
            prefix = "AD";
        } else if (role.equals(User.INSTRUCTOR)) {
            prefix = "IN";
        } else if (role.equals(User.STUDENT)) {
            prefix = "ST";
        } else if (role.equals(User.FACILITIES_OFFICER)) {
            prefix = "FO";
        } else if (role.equals(User.ATTENDANCE_OFFICER)) {
            prefix = "AO";
        }
        int max = 0;
        for (int i = 0; i < users.size(); i++) {
            String id = users.get(i).getID();
            if (id.startsWith(prefix)) {
                int n = Integer.parseInt(id.substring(2));
                if (n > max) {
                    max = n;
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }

    public User createUser(String role, String id, String name, String contact, String password) {
        if (role.equals(User.MANAGER)) {
            return new Manager(id, name, contact, password);
        } else if (role.equals(User.ADMINISTRATOR)) {
            return new Administrator(id, name, contact, password);
        } else if (role.equals(User.INSTRUCTOR)) {
            return new Instructor(id, name, contact, password);
        } else if (role.equals(User.STUDENT)) {
            return new Student(id, name, contact, password);
        } else if (role.equals(User.FACILITIES_OFFICER)) {
            return new FacilitiesOfficer(id, name, contact, password);
        } else {
            return new AttendanceOfficer(id, name, contact, password);
        }
    }

    private void saveUsers() throws IOException {
        PrintWriter write = new PrintWriter(new FileWriter("users.txt"));
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            write.println(u.getRole() + "|" + u.getID() + "|" + u.getName() + "|" + u.getContact()
                    + "|" + u.getPassword() + "|" + u.getExtraData());
        }
        write.close();
    }
}
