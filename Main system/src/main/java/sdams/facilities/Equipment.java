package sdams.facilities;


public class Equipment {
    
    private final String equipmentID;
    private String equipmentName;
    private String category;
    private int quantity;
    private String remark;
    
    public Equipment(String equipmentID, String Name, String category, int qty, String remark){
        
        //validate ID first
        this.equipmentID = Facilities_Validation.valid_ID(equipmentID);
        
        equipmentName = Facilities_Validation.valid_string(Name,"EquipmentName");
        this.category = Facilities_Validation.valid_string(category,"Category");
        quantity = Facilities_Validation.valid_int(qty,"Quantity");
        this.remark = remark;
    }
    
    public void updateEquipmentName(String name){
        equipmentName = Facilities_Validation.valid_string(category,"Category");
    }
    
    public void updateQuantity(int qty){
        quantity = Facilities_Validation.valid_int(qty,"Quantity");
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
    
    public String getCategory(){
        return category;
    }
    
    public int getQty(){
        return quantity;
    }
    
    public String getRemark(){
        return remark;
    }
}
