/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.facilities;

/**
 *
 * @author User
 */
public class Equipment {
    
    private String equipmentID;
    private String equipmentName;
    private String category;
    private int quantity;
    private String remark;
    
    public Equipment(String ID, String Name, String category, int qty, String remark){
        equipmentID = ID;
        equipmentName = Name;
        this.category = category;
        quantity = qty;
        this.remark = remark;
    }
    
    public void updateEquipmentName(String name){
        equipmentName = name;
    }
    
    public void updateQuantity(int qty){
        quantity = qty;
    }
    public void updateRemark(String remark){
        this.remark = remark;
    }
    
    public String viewEquipment(){
        return "Equipment ID: " + equipmentID +
                "\nEquipment Name: " + equipmentName +
                "\nCategory: " + category +
                "\nQuantity: " + quantity +
                "\nRemark: " + remark;
    }
    
    public String getEquipmentID(){
        return equipmentID;
    }
    
    public String getEquipmentName(){
        return equipmentName;
    }
}
