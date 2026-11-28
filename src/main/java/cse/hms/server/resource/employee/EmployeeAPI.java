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
        return employeeManager.create(employee);
    }
    
    public ResultCode load(EmployeeSaveRecord employee){
        return employeeManager.load(employee);
    }
    
    public ResultCode update(int id, EmployeeCreateRecord employee){
        return employeeManager.update(id, employee);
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
        return employeeManager.type();
    }

    public boolean hasKeyedPasswords(){
        return employeeManager.hasKeyedPasswords();
    }

    public int getNextId(){
        return employeeManager.getNextId();
    }

    public ResultRecord<List<EmployeeRead>> searchLastName(String lastName){
        ResultRecord<List<EmployeeRead>> result = employeeManager.searchLastName(lastName);
        return result == null ? new ResultRecord<>(ResultCode.NOT_FOUND) : result;
    }

    public ResultRecord<List<EmployeeRead>> searchName(String name){
        return employeeManager.searchName(name);
    }
}
