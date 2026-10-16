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
public class Employee extends User {
    
    private String password;
    
    private boolean role; 
    //false: STAFF, true: MANAGER

    public Employee(String password, boolean role, int id, String name) {
        super(id, name);
        this.password = password;
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public boolean isRole() {
        return role;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(boolean role) {
        this.role = role;
    }

}
