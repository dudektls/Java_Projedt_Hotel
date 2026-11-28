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
        return customerManager.create(customer);
    }
    
    public ResultCode load(CustomerRead customer){
        return customerManager.load(customer);
    }
    
    public ResultCode update(int id, CustomerCreateRecord customer){
        return customerManager.update(id, customer);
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
        return customerManager.type();
    }

    public int getNextId(){
        return customerManager.getNextId();
    }
    
    public ResultRecord<List<CustomerRead>> searchLastName(String lastName){
        return customerManager.searchLastName(lastName);
    }

    public ResultRecord<List<CustomerRead>> searchName(String name){
        return customerManager.searchName(name);
    }

    public ResultRecord<CustomerRead> searchPhoneNumber(String phoenNumber){
        return customerManager.searchPhoneNumber(phoenNumber);
    }
}

