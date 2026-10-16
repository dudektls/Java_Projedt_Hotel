/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

import java.util.ArrayList;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class UserAPI {
    private final UserManager userManager = new UserManager();
    
    public boolean addUser(String lastName, String phoneNumber, String address, String name){
        return userManager.addCustomer(lastName, phoneNumber, address, name);
    }
    
    public boolean addUser(String password, String loginId, boolean role, String name){
        return userManager.addEmployee(password, loginId, role, name);
    }
    
    public boolean setUser(String lastName, String phoneNumber, String address, int id, String name){
        return userManager.setCustomer(lastName, phoneNumber, address, id, name);
    }
    
    public boolean setUser(String password, String loginId, boolean role, int id, String name){
        return userManager.setEmployee(password, loginId, role, id, name);
    }
    
    public boolean deleteUser(int id){
        if(userManager.isEmployee(id)){
            return userManager.deleteEmployee(id);
        }
        return userManager.deleteCustomer(id);
    }
    
    public ArrayList<Integer> findLastNameToCustomerId(String lastName){
        return userManager.findLastNameToCustomerId(lastName);
    }
    
    public ArrayList<Integer> findNameToUserId(String name){
        return userManager.findNameToUserId(name);
    }
    
    public int findLoginIdToEmployeeId(String loginId){
        return userManager.findLoginIdToEmployeeId(loginId);
    }
    
    public String getName(int id){
        return userManager.getUser(id).getName();
    }
    
    public String getPassword(int id){
        if(userManager.isEmployee(id)){
            Employee employee = (Employee) userManager.getUser(id);
            return employee.getPassword();
        }
        return null;
    }
    
    public String getLoginId(int id){
        if(userManager.isEmployee(id)){
            Employee employee = (Employee) userManager.getUser(id);
            return employee.getLoginId();
        }
        return null;
    }
    
    public boolean isStaff(int id){
        if(userManager.isEmployee(id)){
            Employee employee = (Employee) userManager.getUser(id);
            return !(employee.isRole());
        }
        return false;
    }
    
    public boolean isManager(int id){
        if(userManager.isEmployee(id)){
            Employee employee = (Employee) userManager.getUser(id);
            return employee.isRole();
        }
        return false;
    }
    
    public String getLastName(int id){
        if(userManager.isEmployee(id)){
            return null;
        }
        Customer customer = (Customer) userManager.getUser(id);
        return customer.getLastName();
    }
    
    public String getPhoneNumber(int id){
        if(userManager.isEmployee(id)){
            return null;
        }
        Customer customer = (Customer) userManager.getUser(id);
        return customer.getPhoneNumber();
    }
    
    public String getAddress(int id){
        if(userManager.isEmployee(id)){
            return null;
        }
        Customer customer = (Customer) userManager.getUser(id);
        return customer.getAddress();
    }
}
