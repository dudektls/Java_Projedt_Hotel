/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.employee;

/**
 *
 * @author namgyumo
 */
public record EmployeeCreateRecord(
    String lowPassword,
    String loginId, 
    String lastName,
    String name, 
    boolean role
) {}
