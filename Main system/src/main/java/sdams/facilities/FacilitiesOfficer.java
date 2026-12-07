package sdams.facilities;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */

import sdams.student.User;

public class FacilitiesOfficer extends User{
    
    public FacilitiesOfficer(String userID, String name, String contactNum, String passwordHash) {
        super(userID, name, contactNum, passwordHash);
    }
    
    //User.java mention abstract getRole already
    @Override
    public String getRole(){
        return "Facilities Officer";
    }
}
