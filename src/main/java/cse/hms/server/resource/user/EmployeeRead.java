/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.user;

/**
 *
 * @author namgyumo
 */
public record EmployeeRead(
    String password,
    String loginId, 
    String name, 
    boolean role,
    int id
) {}
