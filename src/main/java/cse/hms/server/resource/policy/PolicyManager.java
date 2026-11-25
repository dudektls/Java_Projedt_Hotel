/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.policy;

import cse.hms.server.ResultCode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 7.
 */
public class PolicyManager {
    private Policy policy = new Policy();
    
    PolicyRead readPolicy(){
        PolicyRead readPolicy = new PolicyRead(policy.getAutoCancelTime(), policy.getLateCheckoutTime(), policy.getGuaranteedPaymentTime(), policy.getLateCheckoutExtraNights(), policy.getModifiedAt());
        return readPolicy;
    }

    ResultCode update(PolicyRead policy){
        if(policy == null){
            return ResultCode.INVALID_REQUEST;
        }
        return updatePolicy(policy.autoCancelTime(), policy.lateCheckOutTime(),
                policy.guaranteedPaymentTime(), policy.lateCheckOutExtraNights());
    }

    ResultCode load(PolicyRead policy){
        if(policy == null){
            return ResultCode.INVALID_REQUEST;
        }
        return loadPolicy(policy.autoCancelTime(), policy.lateCheckOutTime(),
                policy.guaranteedPaymentTime(), policy.lateCheckOutExtraNights(),
                policy.modifiedAt());
    }

    Class<PolicyRead> type(){
        return PolicyRead.class;
    }
    
    ResultCode updatePolicy(LocalTime autoCancelTime, LocalTime lateCheckOutTime, LocalTime guaranteedPaymentTime, int lateCheckOutExtraNights){
        if(lateCheckOutExtraNights <0){
            return ResultCode.INVALID_RANGE;
        }
        Policy newPolicy = new Policy(autoCancelTime, lateCheckOutTime, guaranteedPaymentTime, lateCheckOutExtraNights, LocalDateTime.now(ZoneId.of("Asia/Seoul")));
        policy = newPolicy;
        return ResultCode.SUCCESS;
    }
    
    ResultCode loadPolicy(LocalTime autoCancelTime, LocalTime lateCheckOutTime, LocalTime guaranteedPaymentTime, int lateCheckOutExtraNights, LocalDateTime modifiedAt){
        if(lateCheckOutExtraNights < 0){
            return ResultCode.INVALID_RANGE;
        }
        Policy newPolicy = new Policy(autoCancelTime, lateCheckOutTime, guaranteedPaymentTime, lateCheckOutExtraNights, modifiedAt);
        policy = newPolicy;
        return ResultCode.SUCCESS;
    }
}
