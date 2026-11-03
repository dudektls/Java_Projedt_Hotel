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
    //todo 리펙토링 해야됨.
    private final UserManager userManager = new UserManager();
    
    public boolean createUser(User user){
        if(user instanceof Employee employee){
            return createUser(employee.getPassword(),employee.getLoginId(), employee.isRole(), employee.getName());
        }
        else if(user instanceof Customer customer){
            return createUser(customer.getLastName(),customer.getPhoneNumber(), customer.getAddress(), customer.getName());
        }
        return false;
    }
    
    private boolean createUser(String lastName, String phoneNumber, String address, String name){
        return userManager.createCustomer(lastName, phoneNumber, address, name);
    }
    
    private boolean createUser(String password, String loginId, boolean role, String name){
        return userManager.createEmployee(password, loginId, role, name);
    }
    
    public boolean updateUser(User user){
        if(user instanceof Customer customer){
            return updateUser(customer.getLastName(), customer.getPhoneNumber(), customer.getAddress(), customer.getId(), customer.getName());
        }
        else if(user instanceof Employee employee){
            return updateUser(employee.getPassword(), employee.getLoginId(), employee.isRole(),employee.getId(), employee.getName());
        }
        return false;
    }
    
    private boolean updateUser(String lastName, String phoneNumber, String address, int id, String name){
        return userManager.updateCustomer(lastName, phoneNumber, address, id, name);
    }
    
    private boolean updateUser(String password, String loginId, boolean role, int id, String name){
        return userManager.updateEmployee(password, loginId, role, id, name);
    }
    
    public boolean deleteUser(int id){
        if(userManager.isEmployee(id)){
            return userManager.deleteEmployee(id);
        }
        return userManager.removeCustomer(id);
    }
    
    public ArrayList<Integer> findLastNameToCustomerId(String lastName){
        return userManager.findLastNameToCustomerId(lastName);
    }
    
    public ArrayList<Integer> findNameToUserId(String name){
        return userManager.findNameToUserId(name);
    }
    
    public int login(String employeeLoginId, String password){
        int id = findLoginIdToEmployeeId(employeeLoginId);
        User user = getUser(id);
        if(user instanceof Employee employee){
            if(employee.getPassword().equals(password)){
                return id;
            }
        }
        return -1;
    }
    
    private int findLoginIdToEmployeeId(String loginId){
        return userManager.findLoginIdToEmployeeId(loginId);
    }
    
    public User getUser(int id){
        return userManager.getUser(id);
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
