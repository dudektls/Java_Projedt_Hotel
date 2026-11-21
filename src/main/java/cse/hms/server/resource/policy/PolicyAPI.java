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
        return policyManager.updatePolicy(policy.autoCancelTime(), policy.lateCheckOutTime(), policy.guaranteedPaymentTime(), policy.lateCheckOutExtraNights());
    }
    
    public ResultCode load(PolicyRead policy){
        return policyManager.loadPolicy(policy.autoCancelTime(), policy.lateCheckOutTime(), policy.guaranteedPaymentTime(), policy.lateCheckOutExtraNights(), policy.modifiedAt());
    }
    
    public Class<PolicyRead> type(){
        return PolicyRead.class;
    }
}
    

