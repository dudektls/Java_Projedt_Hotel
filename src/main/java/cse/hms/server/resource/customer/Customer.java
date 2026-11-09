/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
class Customer{
    private final String lastName;
    private final String phoneNumber;
    private final String address;
    private final String name;
    private final int id;

    Customer(String lastName, String phoneNumber, String address, String name, int id) {
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.name = name;
        this.id = id;
    }

    String getLastName() {
        return lastName;
    }

    String getPhoneNumber() {
        return phoneNumber;
    }

    String getAddress() {
        return address;
    }

    String getName() {
        return name;
    }

    int getId() {
        return id;
    }

}

