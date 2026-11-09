/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.employee;

import cse.hms.server.ResultCode;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 3.
 */
class EmployeeManager {
    private final EmployeeHashMap hashMap = new EmployeeHashMap();
    private final Map<String, Integer> loginIdToId = new HashMap<>();
    private int nextId;

    EmployeeManager(int nextId) {
        this.nextId = nextId;
    }
    
    private String passwordToHash(String password){
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    ResultCode createEmployee(String lowPassword, String loginId, String name, boolean role){
        if(lowPassword == null || loginId == null || name == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(loginIdToId.containsKey(loginId)){
            return ResultCode.DUPLICATE;
        }
        String password = passwordToHash(lowPassword);
        int id = nextId;
        Employee employee = new Employee(password, loginId, name, id, role);
        loginIdToId.put(loginId, id);
        hashMap.putEmployee(employee);
        nextId++;
        return ResultCode.SUCCESS;
    }
    
    ResultCode updateEmployee(String lowPassword, String loginId, String name, int id, boolean role){
        if(lowPassword == null || loginId == null || name == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(loginIdToId.containsKey(loginId)&&(loginIdToId.get(loginId)!=id)){
            return ResultCode.DUPLICATE;
        }
        Employee oldEmployee = hashMap.getEmployee(id);
        String password = passwordToHash(lowPassword);
        Employee employee = new Employee(password, loginId, name, id, role);
        if(oldEmployee == null){
            return ResultCode.NOT_FOUND;
        }
        loginIdToId.remove(oldEmployee.getLoginId());
        loginIdToId.put(loginId, id);
        hashMap.putEmployee(employee);
        return ResultCode.SUCCESS;
    }
    
    ResultCode deleteEmployee(int id){
        Employee employee = hashMap.getEmployee(id);
        if(employee == null){
            return ResultCode.NOT_FOUND;
        }
        loginIdToId.remove(employee.getLoginId());
        hashMap.removeEmployee(id);
        return ResultCode.SUCCESS;
    }
    
    EmployeeRead readEmployee(int id){
        Employee employee =  hashMap.getEmployee(id);
        if(employee == null){
            return null;
        }
        EmployeeRead readEmployee = new EmployeeRead(employee.getLoginId(),employee.getName(), employee.isRole(), employee.getId());
        return readEmployee;
    }
    
    ResultCode login(String loginId, String lowPassword){
        if(loginId == null || lowPassword == null){
            return ResultCode.AUTHENTICATION_FAILED;
        }
        if(!(loginIdToId.containsKey(loginId))){
            return ResultCode.AUTHENTICATION_FAILED;
        }
        String password = passwordToHash(lowPassword);
        int id = loginIdToId.get(loginId);
        Employee employee = hashMap.getEmployee(id);
        if(employee.getPassword().equals(password)){
            return ResultCode.SUCCESS;
        }
        return ResultCode.AUTHENTICATION_FAILED;
    }
    
    ResultCode loadEmployee(String password, String loginId, String name, int id, boolean role){
        if(password == null || loginId == null || name == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(hashMap.getEmployee(id) != null || loginIdToId.containsKey(loginId)){
            return ResultCode.DUPLICATE;
        }
        if(nextId <= id){
            nextId = id+1;
        }
        Employee employee = new Employee(password, loginId, name, id, role);
        loginIdToId.put(loginId, id);
        hashMap.putEmployee(employee);
        return ResultCode.SUCCESS;
    }
    
    List<EmployeeSaveRecord> saveEmployee(){
        List<EmployeeSaveRecord> employees =  new ArrayList<>();
        for(Employee employee : hashMap.getEmployeeList()){
            EmployeeSaveRecord employeeSave = new EmployeeSaveRecord(employee.getPassword(), employee.getLoginId(),employee.getName(), employee.isRole(), employee.getId());
            employees.add(employeeSave);
        }
        return employees;
    }
}
