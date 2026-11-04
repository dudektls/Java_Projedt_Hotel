/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

import cse.hms.server.ResultCode;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class UserAPI {
    
    private final UserHashMap hashMap = new UserHashMap();
    private final IdMaker idMaker;
    private final CustomerManager customerManager;
    private final EmployeeManager employeeManager;

    public UserAPI(int nextId) {
        idMaker = new IdMaker(nextId);
        customerManager = new CustomerManager(hashMap, idMaker);
        employeeManager = new EmployeeManager(hashMap, idMaker);
    }
    
    public UserAPI() {
        idMaker = new IdMaker();
        customerManager = new CustomerManager(hashMap, idMaker);
        employeeManager = new EmployeeManager(hashMap, idMaker);
    }
    
    public ResultCode create(String lastName, String phoneNumber, String address, String name){
        return customerManager.createCustomer(lastName, phoneNumber, address, name);
    }
    
    public ResultCode create(String lowPassword, String loginId, String name, boolean role){
        return employeeManager.createEmployee(lowPassword, loginId, name, role);
    }
    
    public ResultCode update(String lastName, String phoneNumber, String address, String name, int id){
        return customerManager.updateCustomer(lastName, phoneNumber, address, name, id);
    }
    
    public ResultCode update(String lowPassword, String loginId, String name, int id, boolean role){
        return employeeManager.updateEmployee(lowPassword, loginId, name, id, role);
    }
    
    public ResultCode load(String lastName, String phoneNumber, String address, String name, int id){
        return customerManager.loadCustomer(lastName, phoneNumber, address, name, id);
    }
    
    public ResultCode load(String password, String loginId, String name, int id, boolean role){
        return employeeManager.loadEmployee(password, loginId, name, id, role);
    }
    
    public ResultCode delete(int id){
        ResultCode code = customerManager.DeleteCustomer(id);
        if(code == ResultCode.NOT_FOUND){
            code = employeeManager.deleteEmployee(id);
        }
        return code;
    }
    
    public CustomerRead readCustomer(int id){
        return customerManager.readCustomer(id);
    }
    
    public EmployeeRead readEmployee(int id){
        return employeeManager.readEmployee(id);
    }
    
    public ResultCode login(String loginId, String lowPassword){
        return employeeManager.login(loginId, lowPassword);
    }
}
