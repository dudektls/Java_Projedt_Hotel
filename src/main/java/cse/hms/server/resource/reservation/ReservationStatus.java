/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package cse.hms.server.resource.reservation;

/**
 *
 * @author namgyumo
 */
public enum ReservationStatus {
    /** 예약 완료 */
    RESERVED,
    
    /** 체크인 완료 */
    CHECKED_IN,
    
    /** 체크아웃 완료 */
    CHECKED_OUT,
    
    /** 예약 취소 */
    CANCELED
}
