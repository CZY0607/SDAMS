/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.facilities;

/**
 *
 * @author User
 */
public class Facilities_Validation {

    //ID format
    public static String valid_ID(String equipmentID){
        if (equipmentID == null || !equipmentID.trim().matches("E\\d{3}")){
                throw new IllegalArgumentException("Equipment ID must follow the format E001.");
        }else{
            return equipmentID.trim();}
    }
    
    //empty string
    public static String valid_string(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }else{
        return value.trim();}
    }

    // negative integer
    public static int valid_int(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }else{
        return value;}
    }
    
}
