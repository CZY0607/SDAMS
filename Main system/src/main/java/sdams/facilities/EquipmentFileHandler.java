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
    
    public void saveAll(ArrayList<Equipment> list) throws IOException {
    DataOutputStream dos = new DataOutputStream(
        new BufferedOutputStream(new FileOutputStream("data/equipment.dat")));
    dos.writeInt(list.size());
    for (Equipment e : list) {
        dos.writeUTF(e.getEquipmentID());
        dos.writeUTF(e.getEquipmentName());
        dos.writeUTF(e.getCategory());
        dos.writeInt(e.getQty());
        dos.writeUTF(e.getRemark());
        
    }
    dos.close();
}
    
    public ArrayList<Equipment> loadAll() throws IOException {
    ArrayList<Equipment> list = new ArrayList<>();
    try {
        DataInputStream dis = new DataInputStream(
            new BufferedInputStream(new FileInputStream("data/equipment.dat")));
        int count = dis.readInt();
        for (int i = 0; i < count; i++) {
            String id = dis.readUTF();
            String name = dis.readUTF();
            String category = dis.readUTF();
            int qty = dis.readInt();
            String remark = dis.readUTF();
            list.add(new Equipment(id, name, category, qty, remark));
        }
        dis.close();
    } catch (FileNotFoundException e) {
    }
    return list;
}
}
