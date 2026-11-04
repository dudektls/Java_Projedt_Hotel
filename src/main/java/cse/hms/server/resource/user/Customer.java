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
public class Customer{
    private final String lastName;
    private final String phoneNumber;
    private final String address;
    private final String name;
    private final int id;

    public Customer(String lastName, String phoneNumber, String address, String name, int id) {
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.name = name;
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

}

