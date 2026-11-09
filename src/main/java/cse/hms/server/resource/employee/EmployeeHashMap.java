/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.employee;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
class EmployeeHashMap {
    private final Map<Integer, Employee> employeeMap = new HashMap<>();
   
    
    void putEmployee(Employee employee){
        employeeMap.put(employee.getId(), employee);
    }
    
    void removeEmployee(int id){
        employeeMap.remove(id);
    }
    
    Employee getEmployee(int employeeId){
        return employeeMap.get(employeeId);
    }
  
    List<Employee> getEmployeeList(){
        List<Employee> employeeList = new ArrayList<>();
        for(Employee employee : employeeMap.values()){
            employeeList.add(employee);
        }
        return employeeList;
    }
}
