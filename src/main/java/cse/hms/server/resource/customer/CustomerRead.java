/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.customer;

/**
 *
 * @author namgyumo
 */
public record CustomerRead(
    String lastName,
    String phoneNumber,
    String address,
    String name,
    int id
) {}
