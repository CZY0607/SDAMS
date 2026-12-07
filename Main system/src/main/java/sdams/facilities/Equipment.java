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
        // remark may be left empty; never keep null because writeUTF(null) would crash when saving
        if (remark == null) {
            this.remark = "";
        } else {
            this.remark = remark.trim();
        }
    }
    
    public void setEquipmentName(String input){
        equipmentName = Facilities_Validation.valid_string(input,"Name");
    }
    
    public void setQuantity(int input){
        quantity = Facilities_Validation.valid_int(input,"Quantity");
    }
    
    public void setCategory(String input){
        category = Facilities_Validation.valid_string(input,"Category");
    }
            
    public void setRemark(String input){
        if (input == null) {
            this.remark = "";
        } else {
            this.remark = input.trim();
        }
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
