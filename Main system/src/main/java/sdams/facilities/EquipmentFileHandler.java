package sdams.facilities;

import java.io.BufferedOutputStream;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

public class EquipmentFileHandler {

    // Rewrites the whole list into data/equipment.dat (count first, then every item).
    public void saveAll(ArrayList<Equipment> list) throws IOException {
        new File("data").mkdirs();   // make sure the data folder exists
            FileOutputStream fos = new FileOutputStream("data/equipment.dat");
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            DataOutputStream dos = new DataOutputStream(bos);
        dos.writeInt(list.size());
        for (Equipment equipment : list) {
            dos.writeUTF(equipment.getEquipmentID());
            dos.writeUTF(equipment.getEquipmentName());
            dos.writeUTF(equipment.getCategory());
            dos.writeInt(equipment.getQty());
            dos.writeUTF(equipment.getRemark());
            dos.writeInt(equipment.getMinStock());
        }
        dos.close();
    }

    // Reads the items back in exactly the same order they were written.
    public ArrayList<Equipment> loadAll() throws IOException {
        ArrayList<Equipment> list = new ArrayList<>();
        try {
            FileInputStream fis = new FileInputStream("data/equipment.dat");
            BufferedInputStream bis = new BufferedInputStream(fis);
            DataInputStream dis = new DataInputStream(bis);
            int count = dis.readInt();
            for (int i = 0; i < count; i++) {
                String id = dis.readUTF();
                String name = dis.readUTF();
                String category = dis.readUTF();
                int qty = dis.readInt();
                String remark = dis.readUTF();
                int minStock = dis.readInt();
                list.add(new Equipment(id, name, category, qty, remark, minStock));
            }
            dis.close();
        } catch (FileNotFoundException e) {
            // first run: no file yet, so just return the empty list
        }
        return list;
    }
}
