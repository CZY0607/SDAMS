
package sdams.facilities;

import sdams.instructor.FacilityProblemService;
import sdams.instructor.FacilityProblem;
import java.util.ArrayList;
import java.util.List;

public class EquipmentInventory {
    
    private static final int FIELDS = 5;
    private final FileStore equipmentFile = new FileStore("equipment.txt");
    
    private final ArrayList<Equipment> EquipmentList = new ArrayList<Equipment>();
    
    public void addEquipment(Equipment equipment_input){
        EquipmentList.add(equipment_input);
    }
    
    public List<Equipment> searchEquipment(String keyword) {
        
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        
        ArrayList<Equipment> searchResult = new ArrayList<Equipment>();

        /**
         * removing the space 
         */
        keyword = keyword.trim();
        
        for (int index = 0; index < EquipmentList.size(); index++) {
            Equipment equipment = EquipmentList.get(index);

            boolean idMatches = equipment.getEquipmentID()
                    .equalsIgnoreCase(keyword);

            boolean nameMatches = equipment.getEquipmentName()
                    .toLowerCase()
                    .contains(keyword.toLowerCase());

            if (idMatches || nameMatches) {
                searchResult.add(equipment);
            }
        }

        return searchResult;
    }

    public boolean updateEquipment(String equipmentID, String name,
                                   int quantity, String remark) {

        for (int index = 0;
                index < EquipmentList.size();
                index++) {
            Equipment equipment = EquipmentList.get(index);

            if (equipment.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                equipment.updateEquipmentName(name);
                equipment.updateQuantity(quantity);
                equipment.updateRemark(remark);
                return true;
            }
        }

        return false;
    }
    
    public List<Equipment> viewAllEquipment(){
        for (int index = 0;
                index < EquipmentList.size();
                index++){
            Equipment equipment = EquipmentList.get(index);
            
            System.out.println(equipment.viewEquipment());
            System.out.println();
    }
        return EquipmentList;
    }
    
    public boolean deleteEquipment(String equipmentID) {
        for (int index = 0; index < EquipmentList.size(); index++) {
            Equipment equipment = EquipmentList.get(index);

            /**
             * compare equipmentID with user input
             */
            if (equipment.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                EquipmentList.remove(index);

                return true;
            }
        }

        return false;
    }
    
    
    public String generateStockReport(String keyword) {
        List<Equipment> searchResult = searchEquipment(keyword);

        String report = "EQUIPMENT STOCK REPORT\n\n";
        
        if (keyword == null || keyword.trim().isEmpty()) {
        searchResult = EquipmentList;
    } else {
        searchResult = searchEquipment(keyword);
    }

        if (searchResult.isEmpty()) {
            report += "No equipment found.";
        } else {
            for (int index = 0;
                    index < searchResult.size();
                    index++) {
                Equipment equipment = searchResult.get(index);

                report += equipment.viewEquipment() + "\n\n";
            }
        }

        return report;
    }
    
    public String generateID(){
        int max = 0;
        for (Equipment e : EquipmentList){
            int num = Integer.parseInt(e.getEquipmentID().substring(1));
            if (num > max){
                max = num;
            }
        }
        return String.format("E%03d", max+1);
    }
    
}
