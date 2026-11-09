/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
public class CustomerHashMap {
     private final Map<Integer, Customer> customerMap = new HashMap<>();
     
     void putCustomer(Customer customer){
        customerMap.put(customer.getId(), customer);
    }
    
    void removeCustomer(int id){
        customerMap.remove(id);
    }
    
    Customer getCustomer(int customerId){
        return customerMap.get(customerId);
    }
    
    List<Customer> getCustomerList(){
        List<Customer> customerList = new ArrayList<>();
        for(Customer customer : customerMap.values()){
            customerList.add(customer);
        }
        return customerList;
    }
}
