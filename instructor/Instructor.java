/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.instructor;

/**
 *
 * @author Cheong Wen Kang
 */

import sdams.general.User;
import sdams.general.Roles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Instructor extends User {
    
    private final List<String> specializations;
    
    //Constructor
    public Instructor(String userID, String name, String contactNum, String passwordHash){
        
        super(userID, name, contactNum, passwordHash);
        this.specializations = new ArrayList<>();
    }
    
    //Constructor: load saved data
    public Instructor(String userID, String name, String contactNum, String passwordHash, String extra){
        
        this(userID, name, contactNum, passwordHash);
        
        if(extra != null && !extra.trim().isEmpty()){
          String[] specs = extra.split("[,;]");
          
          for (String spec : specs){
              if(!spec.trim().isEmpty()){
                addSpecialization(spec);
              }
          } 
        }
    }
    
    //View specializations
    public List<String> getSpecializations() {
        return Collections.unmodifiableList(
                new ArrayList<>(specializations));
    } 
    
    //Add specialization
    public void addSpecialization(String spec){
        
        if(spec == null || spec.trim().isEmpty()){
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }
        
        String newSpec = spec.trim();
        
        //Validate format
        if(!newSpec.matches("[A-Za-z0-9 &/-]{1,30}")){
            throw new IllegalArgumentException("Invalid instructor specialization.");
        }
        
        //Prevent duplicate specializations
        for(String existing : specializations){
            if(existing.equalsIgnoreCase(newSpec)){
                throw new IllegalArgumentException("Specializations already exist.");
            }
        }
        
        specializations.add(newSpec);
    }
    
    //Remove specializations
    public void removeSpecialization(String spec){
        
        if(spec == null || spec.trim().isEmpty()){
            throw new IllegalArgumentException("Specialization cannot be empty.");
        }
        
        String target = spec.trim();
        boolean removed = false;
        
        for (int i = 0; i < specializations.size(); i++){
            
            if(specializations.get(i).equalsIgnoreCase(target)){
                specializations.remove(i);
                removed = true;
                break;
            }
        }
        
        if(!removed){
            throw new IllegalArgumentException("Specialization not found.");
        }
    }
    
    //Method overriding
    @Override
    public String getRole(){
        return Roles.INSTRUCTOR;
    }
    
    //Convert specializations to text
    public String getExtraData(){
        return String.join(";", specializations);
    }
}
