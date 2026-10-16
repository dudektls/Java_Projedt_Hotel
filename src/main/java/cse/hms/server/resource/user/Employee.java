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
    private String loginId;
    
    private boolean role; 
    //false: STAFF, true: MANAGER

    public Employee(String password, String loginId, boolean role, int id, String name) {
        super(id, name);
        this.password = password;
        this.loginId = loginId;
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public String getLoginId() {
        return loginId;
    }

    public boolean isRole() {
        return role;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public void setRole(boolean role) {
        this.role = role;
    }

}
