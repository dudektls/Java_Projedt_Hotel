/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.user.CustomerCreateRecord;
import cse.hms.server.resource.user.CustomerRead;
import cse.hms.server.resource.user.UserAPI;


/**
 *
 * @author namgyumo
 * @since 2026. 11. 4.
 */
final class CustomerInterface implements ResourceInterface <CustomerCreateRecord, CustomerRead> {
    private final UserAPI userapi;

    public CustomerInterface(UserAPI userapi) {
        this.userapi = userapi;
    }
    
    public ResultCode create(CustomerCreateRecord customer){
        return userapi.create(customer.lastName(), customer.phoneNumber(), customer.address(), customer.name());
    }
    
    public ResultCode load(CustomerRead customer){
        return userapi.load(customer.lastName(), customer.phoneNumber(), customer.address(), customer.name(), customer.id());
    }
    
    public ResultCode update(int id, CustomerCreateRecord customer){
        return userapi.update(customer.lastName(), customer.phoneNumber(), customer.address(), customer.name(), id);
    }
    
    public ResultCode delete(int id){
        return userapi.delete(id);
    }
    
    public CustomerRead read(int id){
        return userapi.readCustomer(id);
    }
    
}
