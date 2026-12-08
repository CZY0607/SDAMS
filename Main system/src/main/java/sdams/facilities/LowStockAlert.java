
package sdams.facilities;

import java.util.ArrayList;

public class LowStockAlert {

    public ArrayList<Equipment> getLowStockList(ArrayList<Equipment> list) {
        ArrayList<Equipment> lowStockList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Equipment e = list.get(i);
            if (e.getQty() <= e.getMinStock()) {
                lowStockList.add(e);
            }
        }
        return lowStockList;
    }
}