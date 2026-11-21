/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.employee;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
class Employee {
    
    private final String password;
    private final String loginId;
    private final String lastName;
    private final String name;
    private final int id;
    /** false: STAFF, tue: MANAGER*/
    private final boolean isManager; 

    Employee(String password, String loginId, String lastName, String name, int id, boolean role) {
        this.password = password;
        this.loginId = loginId;
        this.lastName = lastName;
        this.name = name;
        this.id = id;
        this.isManager = role;
    }

    String getPassword() {
        return password;
    }

    String getLoginId() {
        return loginId;
    }
    
    String getLastName(){
        return lastName;
    }

    String getName() {
        return name;
    }

    int getId() {
        return id;
    }

    boolean isRole() {
        return isManager;
    }

}
