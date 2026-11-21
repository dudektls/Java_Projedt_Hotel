/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.food.FoodAPI;
import cse.hms.server.resource.food.OrderRead;
import cse.hms.server.resource.iomanager.IOManagerAPI;
import cse.hms.server.resource.policy.PolicyAPI;
import cse.hms.server.resource.policy.PolicyRead;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 8.
 */
public class DataMoveManager {
    private final IOManagerAPI ioapi;

    public DataMoveManager() throws IOException{
        ioapi = new IOManagerAPI();
    }

    DataMoveManager(IOManagerAPI ioapi){
        this.ioapi = ioapi;
    }
    
    <C,R,S> ResultCode save(ResourceInterface<C,R,S> resource) throws IOException{
        if(resource == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultRecord<List<S>> result = resource.saves();
        if(result == null){
            return ResultCode.INTERNAL_ERROR;
        }
        if(!result.isSuccess()){
            return result.code();
        }
        return ioapi.save(resource.type(), result.object());
    }
    
    ResultCode save(PolicyRead policy) throws IOException{
        if(policy == null){
            return ResultCode.INVALID_REQUEST;
        }
        return ioapi.save(PolicyRead.class, policy);
    }
    
    ResultCode save(MetaDatas metaData)throws IOException {
        if(metaData == null){
            return ResultCode.INVALID_REQUEST;
        }
        return ioapi.save(MetaDatas.class, metaData);
    }
    
    <C, R, S> ResultCode load(ResourceInterface<C, R, S> resource)throws IOException {
        if(resource == null){
            return ResultCode.INVALID_REQUEST;
        }
        List<S> datas = ioapi.load(resource.type());
        if(datas == null){
            return ResultCode.STORAGE_ERROR;
        }
        for(S data : datas){
            ResultCode result = resource.load(data);
            if(result != ResultCode.SUCCESS){
                return result;
            }
        }
        return ResultCode.SUCCESS;
    }
    
    ResultCode loadPolicy(PolicyAPI policy) throws IOException {
        if(policy == null){
            return ResultCode.INVALID_REQUEST;
        }
        PolicyRead loadPolicy = ioapi.loadOne(policy.type());
        if(loadPolicy == null){
            return ResultCode.SUCCESS;
        }
        return policy.load(loadPolicy);
    }
    
    MetaDatas loadMetaData() throws IOException{
        return ioapi.loadOne(MetaDatas.class);
    }

    ResultCode saveOrders(FoodAPI food) throws IOException{
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultRecord<List<OrderRead>> result = food.saveOrders();
        if(!result.isSuccess()){
            return result.code();
        }
        return ioapi.save(food.orderType(), result.object());
    }

    ResultCode loadOrders(FoodAPI food) throws IOException{
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        List<OrderRead> orders = ioapi.load(food.orderType());
        if(orders == null){
            return ResultCode.STORAGE_ERROR;
        }
        for(OrderRead order : orders){
            ResultCode result = food.loadOrder(order);
            if(result != ResultCode.SUCCESS){
                return result;
            }
        }
        return ResultCode.SUCCESS;
    }

    ResultCode savePasswordKey(byte[] key){
        return ioapi.savePasswordKey(key);
    }

    byte[] loadPasswordKey() throws IOException{
        return ioapi.loadPasswordKey();
    }
}
