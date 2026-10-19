/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.resource.user.User;
import cse.hms.server.resource.user.UserAPI;
import java.util.List;


/**
 *
 * @author namgyumo
 * @since 2026. 10. 18.
 */
final class UserInterface implements ResourceInterface<User> {
    private final UserAPI userapi;

    UserInterface(UserAPI userapi) {
        this.userapi = userapi;
    }
    
    public boolean create(User resource){
        return userapi.createUser(resource);
    }
    
    public User read(int id){
        return userapi.getUser(id);
    }
    
    public boolean update(User resource){
        return userapi.updateUser(resource);
    }
    
    public boolean delete(int id){
        return userapi.deleteUser(id);
    }
    
    public List<Integer> findUserIds(UserSearchType type, String value){
        return switch(type){
            case CUSTOMER_LAST_NAME ->
                userapi.findLastNameToCustomerId(value);
                
            case USER_NAME ->
                userapi.findNameToUserId(value);
        };
    }
    
    public int login(String loginId, String password){
        return userapi.login(loginId, password);
    }
}


