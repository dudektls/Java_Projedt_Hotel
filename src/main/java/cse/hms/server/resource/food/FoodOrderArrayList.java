/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import java.util.ArrayList;
import java.util.List;

class FoodOrderArrayList {
    private final List<FoodOrder> orders = new ArrayList<>();

    void putOrder(FoodOrder order){
        for(int i = 0; i < orders.size(); i++){
            if(orders.get(i).getId() == order.getId()){
                orders.set(i, order);
                return;
            }
        }
        orders.add(order);
    }

    void removeOrder(int id){
        orders.removeIf(order -> order.getId() == id);
    }

    FoodOrder getOrder(int id){
        for(FoodOrder order : orders){
            if(order.getId() == id){
                return order;
            }
        }
        return null;
    }

    List<FoodOrder> getOrderList(){
        return new ArrayList<>(orders);
    }
}
