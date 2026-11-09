/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.reservation.ReservationAPI;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationRead;


/**
 *
 * @author namgyumo
 * @since 2026. 11. 6.
 */
public class ReservationInterface implements ResourceInterface <ReservationCreateRecord, ReservationRead> {
    private final ReservationAPI reservationapi;

    public ReservationInterface(ReservationAPI reservationapi) {
        this.reservationapi = reservationapi;
    }
    
    public ResultCode create(ReservationCreateRecord reservation){
        return reservationapi.create(reservation.customerId(), reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(), reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(), reservation.checkIn(), reservation.checkOut());
    }
    
    public ResultCode update(int reservationId, ReservationCreateRecord reservation){
        return reservationapi.update(reservationId, reservation.customerId(), reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(), reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(), reservation.checkIn(), reservation.checkOut());
    }
    
    public ResultCode load(ReservationRead reservation){
        return reservationapi.load(reservation.reservationId(), reservation.customerId(), reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(), reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(), reservation.createdAt(), reservation.modifiedAt(), reservation.checkIn(), reservation.checkOut());
    }
    
    public ResultCode delete(int reservationId){
        return reservationapi.delete(reservationId);
    }
    
    public ReservationRead read(int reservationId){
        return reservationapi.read(reservationId);
    }
}
