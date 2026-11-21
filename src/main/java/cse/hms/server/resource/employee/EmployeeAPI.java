/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.employee;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceInterface;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class EmployeeAPI implements ResourceInterface<EmployeeCreateRecord, EmployeeRead, EmployeeSaveRecord> {
    private final EmployeeManager employeeManager;
    
    public EmployeeAPI(int nextId){
        employeeManager = new EmployeeManager(nextId);
    }

    public EmployeeAPI(byte[] passwordKey, int nextId){
        employeeManager = new EmployeeManager(nextId, passwordKey);
    }

    public EmployeeAPI(byte[] passwordKey){
        this(passwordKey, 0);
    }
    
    public EmployeeAPI(){
        this(0);
    }
        
    public ResultCode create(EmployeeCreateRecord employee){
        if(employee == null){
            return ResultCode.INVALID_REQUEST;
        }
        return employeeManager.createEmployee(employee.lowPassword(), employee.loginId(), employee.lastName(), employee.name(), employee.role());
    }
    
    public ResultCode load(EmployeeSaveRecord employee){
        if(employee == null){
            return ResultCode.INVALID_REQUEST;
        }
        return employeeManager.loadEmployee(employee.password(), employee.loginId(), employee.lastName(), employee.name(), employee.id(), employee.isManager());
    }
    
    public ResultCode update(int id, EmployeeCreateRecord employee){
        if(employee == null){
            return ResultCode.INVALID_REQUEST;
        }
        return employeeManager.updateEmployee(employee.lowPassword(), employee.loginId(), employee.lastName(), employee.name(), id, employee.role());
    }
    
    public ResultCode delete(int id){
        return employeeManager.deleteEmployee(id);
    }
    
    public ResultRecord<EmployeeRead> read(int id){
        return employeeManager.readEmployee(id);
    }
    
    public ResultRecord<EmployeeRead> login(String loginId, String password){
        return employeeManager.login(loginId,password);
    }
    
    public ResultRecord<List<EmployeeSaveRecord>> saves(){
        return employeeManager.saveEmployee();
    }
    
    public Class<EmployeeSaveRecord> type(){
        return EmployeeSaveRecord.class;
    }

    public boolean hasKeyedPasswords(){
        return employeeManager.hasKeyedPasswords();
    }

    public int getNextId(){
        return employeeManager.getNextId();
    }
}
