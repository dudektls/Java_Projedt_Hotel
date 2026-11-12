/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.employee;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 3.
 */
class EmployeeManager {

    private final EmployeeHashMap hashMap = new EmployeeHashMap();
    private final Map<String, Set<Integer>> lastNameToId = new HashMap<>();
    private final Map<String, Integer> loginIdToId = new HashMap<>();
    private int nextId;

    EmployeeManager(int nextId) {
        this.nextId = nextId;
    }
    
    private EmployeeRead makeEmployeeRead(Employee employee){
        EmployeeRead employeeRead = new EmployeeRead(employee.getLoginId(), employee.getLastName(), employee.getName(), employee.isRole(), employee.getId());
        return employeeRead;
    }

    private String passwordToHash(String password) {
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

    ResultCode createEmployee(String lowPassword, String loginId, String lastName, String name, boolean role) {
        if (lowPassword == null || loginId == null || name == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (loginIdToId.containsKey(loginId)) {
            return ResultCode.DUPLICATE;
        }
        String password = passwordToHash(lowPassword);
        int id = nextId;
        Employee employee = new Employee(password, loginId, lastName, name, id, role);
        loginIdToId.put(loginId, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        hashMap.putEmployee(employee);
        nextId++;
        return ResultCode.SUCCESS;
    }

    ResultCode updateEmployee(String lowPassword, String loginId, String lastName, String name, int id, boolean role) {
        if (lowPassword == null || loginId == null || name == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (loginIdToId.containsKey(loginId) && (loginIdToId.get(loginId) != id)) {
            return ResultCode.DUPLICATE;
        }
        Employee oldEmployee = hashMap.getEmployee(id);
        String password = passwordToHash(lowPassword);
        Employee employee = new Employee(password, loginId, lastName, name, id, role);
        if (oldEmployee == null) {
            return ResultCode.NOT_FOUND;
        }
        loginIdToId.remove(oldEmployee.getLoginId());
        deleteLastNameToId(oldEmployee.getLastName(), oldEmployee.getId());
        loginIdToId.put(loginId, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        hashMap.putEmployee(employee);
        return ResultCode.SUCCESS;
    }
    
    private void deleteLastNameToId(String lastName, int id){
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids != null){
            ids.remove(id);
            
            if(ids.isEmpty()){
                lastNameToId.remove(lastName);
            }
        }
    }

    ResultCode deleteEmployee(int id) {
        Employee employee = hashMap.getEmployee(id);
        if (employee == null) {
            return ResultCode.NOT_FOUND;
        }
        loginIdToId.remove(employee.getLoginId());
        deleteLastNameToId(employee.getLastName(), employee.getId());
        hashMap.removeEmployee(id);
        return ResultCode.SUCCESS;
    }

    ResultRecord<EmployeeRead> readEmployee(int id) {
        Employee employee = hashMap.getEmployee(id);
        if (employee == null) {
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
        }
        EmployeeRead readEmployee = makeEmployeeRead(employee);
        ResultRecord result = new ResultRecord(readEmployee);
        return result;
    }

    ResultRecord<EmployeeRead> login(String loginId, String lowPassword) {
        if (loginId == null || lowPassword == null || !(loginIdToId.containsKey(loginId))) {
            ResultRecord result = new ResultRecord(ResultCode.AUTHENTICATION_FAILED);
            return result;
        }
        String password = passwordToHash(lowPassword);
        int id = loginIdToId.get(loginId);
        Employee employee = hashMap.getEmployee(id);
        if (employee.getPassword().equals(password)) {
            EmployeeRead employeeRead = makeEmployeeRead(employee);
            ResultRecord result = new ResultRecord(employeeRead);
            return result;
        }
        ResultRecord result = new ResultRecord(ResultCode.AUTHENTICATION_FAILED);
        return result;
    }

    ResultCode loadEmployee(String password, String loginId, String lastName, String name, int id, boolean role) {
        if (password == null || loginId == null || name == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (hashMap.getEmployee(id) != null || loginIdToId.containsKey(loginId)) {
            return ResultCode.DUPLICATE;
        }
        if (nextId <= id) {
            nextId = id + 1;
        }
        Employee employee = new Employee(password, loginId, lastName, name, id, role);
        loginIdToId.put(loginId, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        hashMap.putEmployee(employee);
        return ResultCode.SUCCESS;
    }

    ResultRecord<List<EmployeeSaveRecord>> saveEmployee() {
        List<EmployeeSaveRecord> employees = new ArrayList<>();
        for (Employee employee : hashMap.getEmployeeList()) {
            EmployeeSaveRecord employeeSave = new EmployeeSaveRecord(employee.getPassword(), employee.getLoginId(), employee.getLastName(), employee.getName(), employee.isRole(), employee.getId());
            employees.add(employeeSave);
        }
        ResultRecord result = new ResultRecord(employees, ResultCode.SUCCESS);
        return result;
    }
    
    ResultRecord<List<EmployeeRead>> searchLastName(String lastName){
        List<EmployeeRead> employees = new ArrayList<>();
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids == null){
            return null;
        }
        for(int id : ids){
            Employee employee = hashMap.getEmployee(id);
            if(employee == null){
                continue;
            }
            EmployeeRead employeeRead = makeEmployeeRead(employee);
            if(employeeRead == null){
                continue;
            }
            employees.add(employeeRead);
        }
        ResultRecord result = new ResultRecord(employees, ResultCode.SUCCESS);
        return result;
    }
}
