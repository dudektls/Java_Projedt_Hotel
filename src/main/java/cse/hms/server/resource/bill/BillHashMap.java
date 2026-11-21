/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.bills;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class BillHashMap {
    private final Map<Integer, Bill> billMap = new HashMap<>();

    void putBill(Bill bill){
        billMap.put(bill.getId(), bill);
    }

    void removeBill(int id){
        billMap.remove(id);
    }

    Bill getBill(int id){
        return billMap.get(id);
    }

    List<Bill> getBillList(){
        return new ArrayList<>(billMap.values());
    }
}
