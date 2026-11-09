/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.reservation;

import cse.hms.server.ResultCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class ReservationAPI {
    private final ReservationManager reservationManager;

    public ReservationAPI(int nextId) {
        reservationManager = new ReservationManager(nextId);
    }
    
    public ReservationAPI(){
        this(0);
    }
        
    public ResultCode create(int customerId, int employeeId, int roomId, int guestsNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut){
        return reservationManager.createReservation(customerId, employeeId, roomId, guestsNumber, price, reservationStatus, paymentStatus, checkIn, checkOut);
    }
    
    public ResultCode update(int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut){
        return reservationManager.updateReservation(reservationId, customerId, employeeId, roomId, guestsNumber, price, reservationStatus, paymentStatus, checkIn, checkOut);
    }
    
    public ResultCode load(int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime createdAt, LocalDateTime modifiedAt, LocalDateTime checkIn, LocalDateTime checkOut){
        return reservationManager.loadReservation(reservationId, customerId, employeeId, roomId, guestsNumber, price, reservationStatus, paymentStatus, createdAt, modifiedAt, checkIn, checkOut);
    }
    
    public ResultCode delete(int reservationId){
        return reservationManager.deleteReservation(reservationId);
    }
    
    public ReservationRead read(int reservationId){
        return reservationManager.read(reservationId);
    }
}
