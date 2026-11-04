/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
class UserHashMap {
    private final Map<Integer, Employee> employeeMap = new HashMap<>();
    private final Map<Integer, Customer> customerMap = new HashMap<>();
    
    void putEmployee(Employee employee){
        employeeMap.put(employee.getId(), employee);
    }
    
    void removeEmployee(int id){
        employeeMap.remove(id);
    }
    
    Employee getEmployee(int employeeId){
        return employeeMap.get(employeeId);
    }
  
     void putCustomer(Customer customer){
        customerMap.put(customer.getId(), customer);
    }
    
    void removeCustomer(int id){
        customerMap.remove(id);
    }
    
    Customer getCustomer(int customerId){
        return customerMap.get(customerId);
    }
}
