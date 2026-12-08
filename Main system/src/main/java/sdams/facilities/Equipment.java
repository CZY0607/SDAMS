package sdams.facilities;


public class Equipment {
    
    private final String equipmentID;
    private String equipmentName;
    private String category;
    private int quantity;
    private String remark;
    private int minStock;
    
    public Equipment(String equipmentID, String Name, String category, int qty, String remark, int minStock){
        
        //validate ID first
        this.equipmentID = Facilities_Validation.valid_ID(equipmentID);
        
        equipmentName = Facilities_Validation.valid_string(Name,"EquipmentName");
        this.category = Facilities_Validation.valid_string(category,"Category");
        quantity = Facilities_Validation.valid_int(qty,"Quantity");
        // remark may be left empty but we never keep null because x writeUTF(null)
        if (remark == null) {
            this.remark = "";
        } else {
            this.remark = remark.trim();
        }
        this.minStock = Facilities_Validation.valid_int(minStock, "Minimum Stock");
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
    
    public void setMinStock(int num){
        this.minStock = Facilities_Validation.valid_int(num, "Minimum Stock");
    }
    
    public String viewEquipment(){
        return "Equipment ID: " + equipmentID +
                "\nEquipment Name: " + equipmentName +
                "\nCategory: " + category +
                "\nQuantity: " + quantity +
                "\nRemark: " + remark +
                "\nMinimum Stock: " + minStock;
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
    
    public int getMinStock(){
        return minStock;
    }
}
