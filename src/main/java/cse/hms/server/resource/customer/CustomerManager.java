/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

import cse.hms.server.ResultCode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 3.
 */
class CustomerManager {
    private final Map<String, Set<Integer>> lastNameToId = new HashMap<>();
    private final Map<String, Integer> phoneNumberToId = new HashMap<>();
    private final CustomerHashMap hashMap = new CustomerHashMap();
    private int nextId;

    CustomerManager(int nextId) {
        this.nextId = nextId;
    }
    
    private CustomerRead makeCustomerRead(Customer customer){
        CustomerRead customerRead = new CustomerRead(customer.getLastName(), customer.getPhoneNumber(), customer.getAddress(), customer.getName(), customer.getId());
        return customerRead;
    }
    
    ResultCode createCustomer(String lastName, String phoneNumber, String address, String name){
        if(lastName == null || phoneNumber == null || address == null || name == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(phoneNumberToId.containsKey(phoneNumber)){
            return ResultCode.DUPLICATE;
        }
        int id = nextId;
        Customer customer = new Customer(lastName, phoneNumber, address, name, id);
        hashMap.putCustomer(customer);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        phoneNumberToId.put(phoneNumber, id);
        nextId++;
        return ResultCode.SUCCESS;
    }
    
    private void deleteLastNameToId(String lastName, int id){
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids != null){
            ids.remove(id);
            
            if(ids.isEmpty()){
                lastNameToId.remove(lastName);
            }
        }
    }
    
    ResultCode updateCustomer(String lastName, String phoneNumber, String address, String name, int id){
        if(lastName == null || phoneNumber == null || address == null || name == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(phoneNumberToId.containsKey(phoneNumber)&&phoneNumberToId.get(phoneNumber)!=id){
            return ResultCode.DUPLICATE;
        }
        
        Customer oldCustomer = hashMap.getCustomer(id);
        if(oldCustomer == null){
            return ResultCode.NOT_FOUND;
        }
        Customer customer = new Customer(lastName, phoneNumber, address, name, id);
        deleteLastNameToId(oldCustomer.getLastName(), id);
        phoneNumberToId.remove(oldCustomer.getPhoneNumber());
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        phoneNumberToId.put(phoneNumber, id);
        hashMap.putCustomer(customer);
        return ResultCode.SUCCESS;
    }
    
    ResultCode DeleteCustomer(int id){
        Customer customer = hashMap.getCustomer(id);
        if(customer == null){
            return ResultCode.NOT_FOUND;
        }
        deleteLastNameToId(customer.getLastName(),id);
        phoneNumberToId.remove(customer.getPhoneNumber());
        hashMap.removeCustomer(id);
        return ResultCode.SUCCESS;
    }
    
    CustomerRead readCustomer(int id){
        Customer customer = hashMap.getCustomer(id);
        if(customer == null){
            return null;
        }
        CustomerRead readCustomer = new CustomerRead(customer.getLastName(), customer.getPhoneNumber(), customer.getAddress(), customer.getName(), customer.getId());
        return readCustomer;
    }
    
    ResultCode loadCustomer(String lastName, String phoneNumber, String address, String name, int id){
        if(lastName == null || phoneNumber == null || address == null || name == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(hashMap.getCustomer(id) != null || phoneNumberToId.containsKey(phoneNumber)){
            return ResultCode.DUPLICATE;
        }
        if(nextId <= id){
            nextId = id+1;
        }
        Customer customer = new Customer(lastName, phoneNumber, address, name, id);
        phoneNumberToId.put(phoneNumber, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        hashMap.putCustomer(customer);
        return ResultCode.SUCCESS;
    }
    
    List<CustomerRead> saveCustomer(){
        List<CustomerRead> customers = new ArrayList<>();
        for(Customer customer : hashMap.getCustomerList()){
            CustomerRead customerSave = makeCustomerRead(customer);
            customers.add(customerSave);
        }
        return customers;
    }
    
    List<CustomerRead> searchLastName(String lastName){
        List<CustomerRead> customers = new ArrayList<>();
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids == null){
            return null;
        }
        for(int id : ids){
            Customer customer = hashMap.getCustomer(id);
            if(customer == null){
                continue;
            }
            CustomerRead customerRead = makeCustomerRead(customer);
            if(customerRead == null){
                continue;
            }
            customers.add(customerRead);
        }
        return customers;
    }
}
