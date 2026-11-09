/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package cse.hms.server.resource.reservation;

/**
 *
 * @author namgyumo
 */
public enum PaymentStatus {
    /** 결제 전 */
    UNPAID,
    
    /** 결제 완료 */
    PAID,
    
    /** 환불 완료 */
    REFUNDED
}
