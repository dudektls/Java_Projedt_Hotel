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
class Customer extends User {
    private final String lastName;
    private final String phoneNumber;
    private final String address;

    public Customer(String lastName, String phoneNumber, String address, int id, String name) {
        super(id, name);
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.address = address;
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
}

