/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceInterface;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
public class CustomerAPI implements ResourceInterface <CustomerCreateRecord, CustomerRead, CustomerRead> {
    private final CustomerManager customerManager;
    
    public CustomerAPI(int nextId){
        customerManager = new CustomerManager(nextId);
    }
    
    public CustomerAPI(){
        this(0);
    }
    
    public ResultCode create(CustomerCreateRecord customer){
        if(customer == null){
            return ResultCode.INVALID_REQUEST;
        }
        return customerManager.createCustomer(customer.lastName(), customer.phoneNumber(), customer.address(), customer.name());
    }
    
    public ResultCode load(CustomerRead customer){
        if(customer == null){
            return ResultCode.INVALID_REQUEST;
        }
        return customerManager.loadCustomer(customer.lastName(), customer.phoneNumber(), customer.address(), customer.name(), customer.id());
    }
    
    public ResultCode update(int id, CustomerCreateRecord customer){
        if(customer == null){
            return ResultCode.INVALID_REQUEST;
        }
        return customerManager.updateCustomer(customer.lastName(), customer.phoneNumber(), customer.address(), customer.name(), id);
    }
    
    public ResultCode delete(int id){
        return customerManager.DeleteCustomer(id);
    }
    
    public ResultRecord<CustomerRead> read(int id){
        return customerManager.readCustomer(id);
    }
    
    public ResultRecord<List<CustomerRead>> saves(){
        return customerManager.saveCustomer();
    }
    
    public Class<CustomerRead> type(){
        return CustomerRead.class;
    }

    public int getNextId(){
        return customerManager.getNextId();
    }
    
    public ResultRecord<List<CustomerRead>> searchLastName(String lastName){
        return customerManager.searchLastName(lastName);
    }
    
    public ResultRecord<CustomerRead> searchPhoneNumber(String phoenNumber){
        return customerManager.searchPhoneNumber(phoenNumber);
    }
}

