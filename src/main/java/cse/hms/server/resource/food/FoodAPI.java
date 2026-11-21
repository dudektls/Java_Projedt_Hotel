/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.food;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceInterface;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class FoodAPI implements ResourceInterface<FoodCreateRecord, FoodRead, FoodRead>{
    private final FoodManager foodManager;
    private final FoodOrderManager orderManager;

    public FoodAPI(int nextId, int nextOrderId){
        foodManager = new FoodManager(nextId);
        orderManager = new FoodOrderManager(foodManager, nextOrderId);
    }

    public FoodAPI(int nextId){
        this(nextId, 0);
    }

    public FoodAPI(){
        this(0, 0);
    }

    public ResultCode create(FoodCreateRecord food){
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        return foodManager.create(food);
    }

    public ResultCode load(FoodRead food){
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        return foodManager.load(food);
    }

    public ResultRecord<FoodRead> read(int id){
        return foodManager.read(id);
    }

    public ResultCode update(int id, FoodCreateRecord food){
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        return foodManager.update(id, food);
    }

    public ResultCode delete(int id){
        return foodManager.delete(id);
    }

    public ResultRecord<List<FoodRead>> searchName(String name){
        return foodManager.searchName(name);
    }

    public ResultRecord<List<FoodRead>> saves(){
        return foodManager.saves();
    }

    public Class<FoodRead> type(){
        return foodManager.type();
    }

    public int getNextId(){
        return foodManager.getNextId();
    }

    public int getNextOrderId(){
        return orderManager.getNextOrderId();
    }

    public ResultCode createOrder(OrderCreateRecord order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        return orderManager.createOrder(order);
    }

    public ResultCode loadOrder(OrderRead order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        return orderManager.loadOrder(order);
    }

    public ResultRecord<OrderRead> readOrder(int id){
        return orderManager.readOrder(id);
    }

    public ResultCode updateOrder(int id, OrderCreateRecord order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        return orderManager.updateOrder(id, order);
    }

    public ResultCode deleteOrder(int id){
        return orderManager.deleteOrder(id);
    }

    public ResultRecord<List<OrderRead>> searchOrdersByReservationId(int reservationId){
        return orderManager.searchOrdersByReservationId(reservationId);
    }

    public ResultRecord<List<OrderRead>> saveOrders(){
        return orderManager.saveOrders();
    }

    public Class<OrderRead> orderType(){
        return orderManager.orderType();
    }
}
