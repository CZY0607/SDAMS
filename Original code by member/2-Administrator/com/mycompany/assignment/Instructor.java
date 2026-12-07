package com.mycompany.assignment;

import java.util.ArrayList;

public class Instructor extends User {

    private ArrayList<String> specializations = new ArrayList<String>();

    public Instructor(String userID, String name, String contactNum, String password) {
        super(userID, name, contactNum, password);
    }

    public ArrayList<String> getSpecializations() {
        return specializations;
    }

    public void addSpecialization(String spec) {
        specializations.add(spec);
    }

    public void removeSpecialization(String spec) {
        specializations.remove(spec);
    }

    @Override
    public String getRole() {
        return User.INSTRUCTOR;
    }

    @Override
    public String getExtraData() {
        String text = "";
        for (int i = 0; i < specializations.size(); i++) {
            text += specializations.get(i) + ";";
        }
        return text;
    }

    @Override
    public void setExtraData(String data) {
        specializations.clear();
        String[] parts = data.split(";");
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                specializations.add(parts[i]);
            }
        }
    }
}
