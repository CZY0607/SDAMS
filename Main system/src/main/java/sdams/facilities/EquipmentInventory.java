
package sdams.facilities;

import java.io.IOException;
import java.util.ArrayList;

public class EquipmentInventory {

    private final EquipmentFileHandler fileHandler = new EquipmentFileHandler();
    private final ArrayList<Equipment> EquipmentList = new ArrayList<>();

    public EquipmentInventory() throws IOException {
        EquipmentList.addAll(fileHandler.loadAll());
    }

    public String addEquipment(String name, String category, int qty, String remark, int minStock)
            throws IOException {
        String id = generateID();
        Equipment equipment = new Equipment(id, name, category, qty, remark, minStock);
        EquipmentList.add(equipment);
        fileHandler.saveAll(EquipmentList);
        return id;
    }

    public ArrayList<Equipment> searchEquipment(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return EquipmentList;
        }

        String lowerKeyword = keyword.trim().toLowerCase();
        ArrayList<Equipment> searchResult = new ArrayList<>();

        for (Equipment equipment : EquipmentList) {
            boolean idMatches = equipment.getEquipmentID()
                    .toLowerCase()
                    .contains(lowerKeyword);
            boolean nameMatches = equipment.getEquipmentName()
                    .toLowerCase()
                    .contains(lowerKeyword);

            if (idMatches || nameMatches) {
                searchResult.add(equipment);
            }
        }

        return searchResult;
    }

    public Equipment findByID(String id) {
        for (Equipment equipment : EquipmentList) {
            if (equipment.getEquipmentID().equalsIgnoreCase(id)) {
                return equipment;
            }
        }
        return null;
    }

    public void updateEquipment(String id, String name, String category, int qty, String remark, int minStock) throws IOException {
        Equipment equipment = findByID(id);
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment " + id + " not found.");
        }

        equipment.setEquipmentName(name);
        equipment.setCategory(category);
        equipment.setQuantity(qty);
        equipment.setRemark(remark);
        equipment.setMinStock(minStock);
        fileHandler.saveAll(EquipmentList);
    }

    public ArrayList<Equipment> viewAllEquipment() {
        return EquipmentList;
    }

    public boolean deleteEquipment(String equipmentID) throws IOException {
        for (int index = 0; index < EquipmentList.size(); index++) {
            Equipment equipment = EquipmentList.get(index);
            if (equipment.getEquipmentID().equalsIgnoreCase(equipmentID)) {
                EquipmentList.remove(index);
                fileHandler.saveAll(EquipmentList);
                return true;
            }
        }

        return false;
    }


    public String generateStockReport(String keyword) {
        ArrayList<Equipment> searchResult = searchEquipment(keyword);
        return buildStockReport(searchResult);
    }

    public String buildStockReport(ArrayList<Equipment> searchResult) {
        String report = "EQUIPMENT STOCK REPORT\n\n";
        if (searchResult.isEmpty()) {
            report += "No equipment found.";
        } else {
            for (Equipment equipment : searchResult) {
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