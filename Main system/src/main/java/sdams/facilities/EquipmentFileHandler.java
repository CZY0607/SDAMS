package sdams.facilities;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class EquipmentFileHandler {

    // id|name|category|qty|remark|minStock
    public void saveAll(ArrayList<Equipment> list) throws IOException {
        new File("data").mkdirs();   // make sure the data folder exists
        PrintWriter writer = new PrintWriter(new FileWriter("data/equipment.txt"));
        for (int i = 0; i < list.size(); i++) {
            Equipment equipment = list.get(i);
            String line = clean(equipment.getEquipmentID())
                    + "|" + clean(equipment.getEquipmentName())
                    + "|" + clean(equipment.getCategory())
                    + "|" + equipment.getQty()
                    + "|" + clean(equipment.getRemark())
                    + "|" + equipment.getMinStock();
            writer.println(line);
        }
        writer.close();
    }

    public ArrayList<Equipment> loadAll() throws IOException {
        ArrayList<Equipment> list = new ArrayList<>();
        File file = new File("data/equipment.txt");
        if (!file.exists()) {
            return list;
        }
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                String[] fields = line.split("\\|", -1);
                if (fields.length != 6) {
                    reader.close();
                    throw new IOException("Invalid line in data/equipment.txt: " + line);
                }
                String id = fields[0];
                String name = fields[1];
                String category = fields[2];
                int qty = Integer.parseInt(fields[3]);
                String remark = fields[4];
                int minStock = Integer.parseInt(fields[5]);
                list.add(new Equipment(id, name, category, qty, remark, minStock));
            }
        }
        reader.close();
        return list;
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        String result = value.replace("|", "/");
        result = result.replace("\r", " ");
        result = result.replace("\n", " ");
        return result;
    }
}


