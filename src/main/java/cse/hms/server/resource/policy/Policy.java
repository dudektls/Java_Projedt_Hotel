/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.policy;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 7.
 */
class Policy {
    private final LocalTime autoCancelTime;
    private final LocalTime lateCheckOutTime;
    private final LocalTime guaranteedPaymentTime;
    private final int lateCheckOutExtraNights;
    private final LocalDateTime modifiedAt;

    Policy(LocalTime autoCancelTime, LocalTime lateCheckoutTime, LocalTime guaranteedPaymentTime, int lateCheckoutExtraNights, LocalDateTime modifiedAt) {
        this.autoCancelTime = autoCancelTime;
        this.lateCheckOutTime = lateCheckoutTime;
        this.guaranteedPaymentTime = guaranteedPaymentTime;
        this.lateCheckOutExtraNights = lateCheckoutExtraNights;
        this.modifiedAt = modifiedAt;
    }

    Policy() {
        this(LocalTime.of(18,0), LocalTime.of(11,0), LocalTime.of(18,0), 1, null);
    }

    LocalTime getAutoCancelTime() {
        return autoCancelTime;
    }

    LocalTime getLateCheckoutTime() {
        return lateCheckOutTime;
    }

    LocalTime getGuaranteedPaymentTime() {
        return guaranteedPaymentTime;
    }

    int getLateCheckoutExtraNights() {
        return lateCheckOutExtraNights;
    }
    
    LocalDateTime getModifiedAt(){
        return modifiedAt;
    }
}
