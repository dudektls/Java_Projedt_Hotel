/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.policy;

import cse.hms.server.ResultCode;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class PolicyAPI {
    private final PolicyManager policyManager = new PolicyManager();
    
    public PolicyRead read(){
        return policyManager.readPolicy();
    }
    
    public ResultCode update(PolicyRead policy){
        return policyManager.update(policy);
    }
    
    public ResultCode load(PolicyRead policy){
        return policyManager.load(policy);
    }
    
    public Class<PolicyRead> type(){
        return policyManager.type();
    }
}
    

