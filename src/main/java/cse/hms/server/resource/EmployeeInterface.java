/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.user.EmployeeCreateRecord;
import cse.hms.server.resource.user.EmployeeRead;
import cse.hms.server.resource.user.UserAPI;


/**
 *
 * @author namgyumo
 * @since 2026. 10. 18.
 */
final class EmployeeInterface implements ResourceInterface<EmployeeCreateRecord, EmployeeRead> {
    private final UserAPI userapi;

    EmployeeInterface(UserAPI userapi) {
        this.userapi = userapi;
    }
    
    public ResultCode create(EmployeeCreateRecord employee){
        return userapi.create(employee.lowPassword(), employee.loginId(), employee.name(), employee.role());
    }
    
    public ResultCode load(EmployeeRead employee){
        return userapi.load(employee.password(), employee.loginId(), employee.name(), employee.id(), employee.role());
    }
    
    public ResultCode update(int id, EmployeeCreateRecord employee){
        return userapi.update(employee.lowPassword(), employee.loginId(), employee.name(), id, employee.role());
    }
    
    public ResultCode delete(int id){
        return userapi.delete(id);
    }
    
    public EmployeeRead read(int id){
        return userapi.readEmployee(id);
    }
    
    public ResultCode login(String loginId, String password){
        return userapi.login(loginId,password);
    }
}


