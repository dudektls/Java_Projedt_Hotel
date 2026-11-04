/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class Employee {
    
    private final String password;
    private final String loginId;
    private final String name;
    private final int id;
    private final boolean role; 
    //false: STAFF, true: MANAGER

    public Employee(String password, String loginId, String name, int id, boolean role) {
        this.password = password;
        this.loginId = loginId;
        this.name = name;
        this.id = id;
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public boolean isRole() {
        return role;
    }

}
