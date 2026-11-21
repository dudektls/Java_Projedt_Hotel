/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.policy;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 *
 * @author namgyumo
 */
public record PolicyRead(
    LocalTime autoCancelTime,
    LocalTime lateCheckOutTime,
    LocalTime guaranteedPaymentTime,
    int lateCheckOutExtraNights,
    LocalDateTime modifiedAt
    ) {}
