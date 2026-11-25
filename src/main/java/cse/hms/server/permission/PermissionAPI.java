/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.permission;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.employee.EmployeeAPI;
import cse.hms.server.resource.employee.EmployeeRead;

/** 명령 계층에 권한 기능을 제공하는 진입점. */
public class PermissionAPI {
    private final PermissionManager manager = new PermissionManager();

    public ResultRecord<String> login(EmployeeAPI employees, String loginId, String password) {
        return manager.login(employees, loginId, password);
    }

    public ResultRecord<Integer> employeeId(String token) {
        return manager.employeeId(token);
    }

    public ResultCode check(String token, EmployeeRead employee, Permission required) {
        return manager.check(token, employee, required);
    }

    public ResultCode logout(String token) {
        return manager.logout(token);
    }
}
