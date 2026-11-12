/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.ResultCode;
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
    private final IOManagerAPI ioapi = new IOManagerAPI();
    
    <C,R,S> ResultCode save(ResourceInterface<C,R,S> resource) throws IOException{
        if(resource == null){
            return ResultCode.INVALID_REQUEST;
        }
        return ioapi.save(resource.type(), resource.saves());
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
            resource.load(data);
        }
        return ResultCode.SUCCESS;
    }
    
    ResultCode loadPolicy(PolicyAPI policy) throws IOException {
        PolicyRead loadPolicy = ioapi.loadOne(policy.type());
        if(loadPolicy == null){
            return ResultCode.STORAGE_ERROR;
        }        
        policy.load(loadPolicy);
        return ResultCode.SUCCESS;
    }
    
    MetaDatas loadMetaData() throws IOException{
        return ioapi.loadOne(MetaDatas.class);
    }
}
