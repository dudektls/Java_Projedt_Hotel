/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
class UserManager {
    private final Map<String, Set<Integer>> lastNameToCustomerId = new HashMap<>();
    private final Map<String, Integer> loginIdToEmployeeId = new HashMap<>();
    private final Map<String, Set<Integer>> nameToUserId = new HashMap<>();
    private final UserHashMap userHashMap = new UserHashMap();
    private int nextUserId = 1;
    
    public User getUser(int id){
        return userHashMap.getUser(id);
    }
    
    public boolean createCustomer(String lastName, String phoneNumber, String address, String name){
        if(userHashMap.isDuplicateCustomer(phoneNumber)){
            return false;
        }
        int id = nextUserId++;
        User customer = new Customer(lastName, phoneNumber, address, id, name);
        userHashMap.putUser(customer);
        lastNameToCustomerId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        //computeIfAbsent()는 해당 성에 대응하는 Set이 없으면 새로 생성하고, 있으면 기존 Set을 반환하는 메서드임.
        nameToUserId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
        return true;
    }
    
    public boolean removeCustomer(int id){
        User user = userHashMap.getUser(id);
        
        if(!(user instanceof Customer customer)){
            return false;
        }
        
        Set<Integer> lastNameIds = lastNameToCustomerId.get(customer.getLastName());
        
        if(lastNameIds != null){
            lastNameIds.remove(id);
            
            if(lastNameIds.isEmpty()){
                lastNameToCustomerId.remove(customer.getLastName());
            }
        }
        
        Set<Integer> nameIds = nameToUserId.get(customer.getName());
        
        if(nameIds != null){
            nameIds.remove(id);
            
            if(nameIds.isEmpty()){
                nameToUserId.remove(customer.getName());
            }
        }
        
        userHashMap.removeUser(id);
        
        return true;
    }
    
    public boolean updateCustomer(String lastName, String phoneNumber, String address, int id, String name){
        User user = userHashMap.getUser(id);
        
        if(!(user instanceof Customer customer)){
            return false;
        }
        
        if(!(customer.getPhoneNumber().equals(phoneNumber))){
            if(userHashMap.isDuplicateCustomer(phoneNumber)){
                return false;
            }
        }
        
        if(!(customer.getLastName().equals(lastName))){
            Set<Integer> nameIds = lastNameToCustomerId.get(customer.getLastName());
            if(nameIds != null){
                nameIds.remove(id);
                if(nameIds.isEmpty()){
                    lastNameToCustomerId.remove(customer.getLastName());
                }
            }
            lastNameToCustomerId.computeIfAbsent(lastName, key -> new HashSet()).add(id);
        }
        if(!(customer.getName().equals(name))){
            Set<Integer> nameIds = nameToUserId.get(customer.getName());
            if(nameIds != null){
                nameIds.remove(id);
                if(nameIds.isEmpty()){
                    nameToUserId.remove(customer.getName());
                }
            }
            nameToUserId.computeIfAbsent(name, key -> new HashSet()).add(id);
        }
        
        User newCustomer = new Customer(lastName, phoneNumber, address, id, name);
        
        userHashMap.putUser(newCustomer);
        
        return true;
    }
    
    public boolean createEmployee(String password, String loginId, boolean role, String name){
        if(userHashMap.isDuplicateEmployee(loginId)){
            return false;
        }
        int id = nextUserId++;
        User user = new Employee(password, loginId, role, id, name);
        userHashMap.putUser(user);
        loginIdToEmployeeId.put(loginId, id);
        nameToUserId.computeIfAbsent(name, key -> new HashSet()).add(id);
        return true;
    } 
    
    public boolean deleteEmployee(int id){
        User user = userHashMap.getUser(id);
        
        if(!(user instanceof Employee employee)){
            return false;
        }
        
        loginIdToEmployeeId.remove(employee.getLoginId());
        
        Set<Integer> nameIds = nameToUserId.get(employee.getName());
        if(nameIds != null){
            nameIds.remove(employee.getId());
            if(nameIds.isEmpty()){
                nameToUserId.remove(employee.getName());
            }
        }
        userHashMap.removeUser(id);
        
        return true;
    }
    
    public boolean updateEmployee(String password, String loginId, boolean role, int id, String name){
        User user = userHashMap.getUser(id);
        
        if(!(user instanceof Employee employee)){
            return false;
        }
        
        if(!(employee.getLoginId().equals(loginId))){
            if(userHashMap.isDuplicateEmployee(loginId)){
                return false;
            }
            loginIdToEmployeeId.remove(employee.getLoginId());
            loginIdToEmployeeId.put(loginId,id);
        }
        
        if(!(employee.getName().equals(name))){
            Set<Integer> nameIds = nameToUserId.get(employee.getName());
            if(nameIds != null){
                nameIds.remove(id);
                if(nameIds.isEmpty()){
                    nameToUserId.remove(employee.getName());
                }
            }
            nameToUserId.computeIfAbsent(name, key -> new HashSet()).add(id);
        }
        
        User newEmployee = new Employee(password, loginId, role, id, name);
        
        userHashMap.putUser(newEmployee);
        return true;
    }
    
    public ArrayList<Integer> findLastNameToCustomerId(String lastName){
        Set<Integer> ids = lastNameToCustomerId.get(lastName);
        
        if(ids == null){
            return new ArrayList<>();
        }
        
        return new ArrayList<>(ids);
    }
    
    public ArrayList<Integer> findNameToUserId(String name){
        Set<Integer> ids = nameToUserId.get(name);
        
        if(ids == null){
            return new ArrayList<>();
        }
        
        return new ArrayList<>(ids);
    }
    
    public int findLoginIdToEmployeeId(String loginId){
        if(loginIdToEmployeeId.get(loginId) == null){
            return -1;
        }
        return loginIdToEmployeeId.get(loginId);
    }
    
    public boolean isEmployee(int id){
        User user = userHashMap.getUser(id);
        return user instanceof Employee;
    }
}
