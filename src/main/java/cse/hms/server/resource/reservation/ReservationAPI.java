/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.reservation;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceInterface;
import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class ReservationAPI implements ResourceInterface<ReservationCreateRecord, ReservationRead, ReservationRead> {

    private final ReservationManager reservationManager;

    public ReservationAPI(int nextId) {
        reservationManager = new ReservationManager(nextId);
    }

    public ReservationAPI() {
        this(0);
    }

    public ResultCode create(ReservationCreateRecord reservation) {
        if (reservation == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return reservationManager.createReservation(reservation.customerId(), reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(), reservation.creditNumber(), reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(), reservation.checkIn(), reservation.checkOut(), reservation.expectedCheckIn(), reservation.expectedCheckOut());
    }

    public ResultCode update(int reservationId, ReservationCreateRecord reservation) {
        if (reservation == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return reservationManager.updateReservation(reservationId, reservation.customerId(), reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(), reservation.creditNumber(), reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(), reservation.checkIn(), reservation.checkOut(), reservation.expectedCheckIn(), reservation.expectedCheckOut());
    }

    public ResultCode load(ReservationRead reservation) {
        if (reservation == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return reservationManager.loadReservation(reservation.reservationId(), reservation.customerId(), reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(), reservation.creditNumber(), reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(), reservation.createdAt(), reservation.modifiedAt(), reservation.checkIn(), reservation.checkOut(), reservation.expectedCheckIn(), reservation.expectedCheckOut());
    }

    public ResultCode delete(int reservationId) {
        return reservationManager.deleteReservation(reservationId);
    }

    public ResultRecord<ReservationRead> read(int reservationId) {
        return reservationManager.read(reservationId);
    }

    public ResultRecord<List<ReservationRead>> saves() {
        return reservationManager.save();
    }

    public Class<ReservationRead> type() {
        return ReservationRead.class;
    }

    public int getNextId() {
        return reservationManager.getNextId();
    }

    public ResultRecord<List<ReservationRead>> searchByRoomId(int roomId) {
        return reservationManager.searchByRoomId(roomId);
    }

    ResultRecord<List<ReservationRead>> searchByEmployeeId(int employeeId) {
        return reservationManager.searchByEmployeeId(employeeId);
    }

    ResultRecord<List<ReservationRead>> searchByCustomerId(int customerId) {
        return reservationManager.searchByCustomerId(customerId);
    }

    ResultRecord<List<ReservationRead>> searchByCheckIn(LocalDateTime checkIn) {
        return reservationManager.searchByCheckIn(checkIn);
    }

    ResultRecord<List<ReservationRead>> searchByCheckOut(LocalDateTime checkOut) {
        return reservationManager.searchByCheckOut(checkOut);
    }
}
