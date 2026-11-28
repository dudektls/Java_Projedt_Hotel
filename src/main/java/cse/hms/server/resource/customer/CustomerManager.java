/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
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
    private final Map<String, Set<Integer>> nameToId = new HashMap<>();
    private final Map<String, Integer> phoneNumberToId = new HashMap<>();
    private final CustomerHashMap hashMap = new CustomerHashMap();
    private int nextId;

    CustomerManager(int nextId) {
        this.nextId = nextId;
    }

    int getNextId(){
        return nextId;
    }
    
    private CustomerRead makeCustomerRead(Customer customer){
        CustomerRead customerRead = new CustomerRead(customer.getLastName(), customer.getPhoneNumber(), customer.getAddress(), customer.getName(), customer.getId());
        return customerRead;
    }
    
    ResultCode create(CustomerCreateRecord customer) {
        if (customer == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return createCustomer(customer.lastName(), customer.phoneNumber(),
                customer.address(), customer.name());
    }

    ResultCode load(CustomerRead customer) {
        if (customer == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return loadCustomer(customer.lastName(), customer.phoneNumber(),
                customer.address(), customer.name(), customer.id());
    }

    ResultCode update(int id, CustomerCreateRecord customer) {
        if (customer == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return updateCustomer(customer.lastName(), customer.phoneNumber(),
                customer.address(), customer.name(), id);
    }

    Class<CustomerRead> type() {
        return CustomerRead.class;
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
        nameToId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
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

    private void deleteNameToId(String name, int id){
        Set<Integer> ids = nameToId.get(name);
        if(ids != null){
            ids.remove(id);
            if(ids.isEmpty()){
                nameToId.remove(name);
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
        deleteNameToId(oldCustomer.getName(), id);
        phoneNumberToId.remove(oldCustomer.getPhoneNumber());
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        nameToId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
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
        deleteNameToId(customer.getName(), id);
        phoneNumberToId.remove(customer.getPhoneNumber());
        hashMap.removeCustomer(id);
        return ResultCode.SUCCESS;
    }
    
    ResultRecord<CustomerRead> readCustomer(int id){
        Customer customer = hashMap.getCustomer(id);
        if(customer == null){
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
        }
        CustomerRead readCustomer = new CustomerRead(customer.getLastName(), customer.getPhoneNumber(), customer.getAddress(), customer.getName(), customer.getId());
        ResultRecord result = new ResultRecord(readCustomer);
        return result;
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
        nameToId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
        hashMap.putCustomer(customer);
        return ResultCode.SUCCESS;
    }
    
    ResultRecord<List<CustomerRead>> saveCustomer(){
        List<CustomerRead> customers = new ArrayList<>();
        for(Customer customer : hashMap.getCustomerList()){
            CustomerRead customerSave = makeCustomerRead(customer);
            customers.add(customerSave);
        }
        ResultRecord result = new ResultRecord(customers);
        return result;
    }
    
    ResultRecord<List<CustomerRead>> searchLastName(String lastName){
        if(lastName == null){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        List<CustomerRead> customers = new ArrayList<>();
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids == null){
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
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
        ResultRecord result = new ResultRecord(customers);
        return result;
    }
    
    ResultRecord<List<CustomerRead>> searchName(String name){
        if(name == null){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        Set<Integer> ids = nameToId.get(name);
        if(ids == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        List<CustomerRead> customers = new ArrayList<>();
        for(int id : ids){
            Customer customer = hashMap.getCustomer(id);
            if(customer == null){
                continue;
            }
            CustomerRead customerRead = makeCustomerRead(customer);
            if(customerRead != null){
                customers.add(customerRead);
            }
        }
        return new ResultRecord<>(customers);
    }

    ResultRecord<CustomerRead> searchPhoneNumber(String phoneNumber){
        if(phoneNumber == null){
            ResultRecord result = new ResultRecord(ResultCode.INVALID_REQUEST);
            return result;
        }
        if(!(phoneNumberToId.containsKey(phoneNumber))){
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
        }
        Customer customer = hashMap.getCustomer(phoneNumberToId.get(phoneNumber));
        if(customer == null){
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
        }
        CustomerRead customerRead = makeCustomerRead(customer);
        ResultRecord result = new ResultRecord(customerRead);
        return result;
    }
}
