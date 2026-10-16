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
    private final Map<Integer, User> userMap = new HashMap<>();
    
    public void addUser(User user){
        userMap.put(user.getId(), user);
    }
    
    public void deleteUser(int id){
        userMap.remove(id);
    }
    
    public User getUser(int userId){
        return userMap.get(userId);
    }
    
    public boolean isDuplicateCustomer(String phoneNumber){
        for(User user : userMap.values()){
            if(user instanceof Customer customer){
                if(customer.getPhoneNumber().equals(phoneNumber)){
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean isDuplicateEmployee(String loginId){
        for(User user : userMap.values()) {
            if(user instanceof Employee employee){
                if(employee.getLoginId().equals(loginId)){
                    return true;
                }
            }
        }
        return false;
    }
}
