/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.reservation;

import cse.hms.server.ResultCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 18.
 */
class ReservationManager {

    private final ReservationHashMap reservationMap = new ReservationHashMap();
    private int nextReservationId;

    ReservationManager(int nextReservationId) {
        this.nextReservationId = nextReservationId;
    }

    private ResultCode isInvalidRange(BigDecimal price, int guestNumber, LocalDateTime checkIn, LocalDateTime checkOut) {
        if (price == null || checkIn == null || checkOut == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (price.signum() < 0 || guestNumber < 1 || !checkIn.isBefore(checkOut)) {
            return ResultCode.INVALID_RANGE;
        }
        return ResultCode.SUCCESS;
    }

    ResultCode createReservation(int customerId, int employeeId, int roomId, int guestsNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut) {
        if (ResultCode.SUCCESS != isInvalidRange(price, guestsNumber, checkIn, checkOut)) {
            return isInvalidRange(price, guestsNumber, checkIn, checkOut);
        }
        if (reservationStatus == null || paymentStatus == null || checkIn == null || checkOut == null) {
            return ResultCode.INVALID_REQUEST;
        }
        Reservation reservation = new Reservation(nextReservationId, customerId, employeeId, roomId, guestsNumber, price, reservationStatus, paymentStatus, checkIn, checkOut);
        if (reservationMap.isCrashedReservation(reservation)) {
            return ResultCode.CONFLICT;
        }
        reservationMap.putReservation(nextReservationId, reservation);
        nextReservationId++;
        return ResultCode.SUCCESS;
    }

    ResultCode updateReservation(int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut) {
        if (ResultCode.SUCCESS != isInvalidRange(price, guestsNumber, checkIn, checkOut)) {
            return isInvalidRange(price, guestsNumber, checkIn, checkOut);
        }
        if (reservationStatus == null || paymentStatus == null || checkIn == null || checkOut == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (reservationMap.getReservation(reservationId) == null) {
            return ResultCode.NOT_FOUND;
        }
        Reservation oldReservation = reservationMap.getReservation(reservationId);
        Reservation reservation = new Reservation(reservationId, customerId, employeeId, roomId, guestsNumber, price, reservationStatus, paymentStatus, oldReservation.getCreatedAt(), checkIn, checkOut);
        if (reservationMap.isCrashedReservation(reservation, oldReservation)) {
            return ResultCode.CONFLICT;
        }
        reservationMap.putReservation(reservationId, reservation);
        return ResultCode.SUCCESS;
    }

    ResultCode loadReservation(int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime createdAt, LocalDateTime modifiedAt, LocalDateTime checkIn, LocalDateTime checkOut) {
        if (ResultCode.SUCCESS != isInvalidRange(price, guestsNumber, checkIn, checkOut)) {
            return isInvalidRange(price, guestsNumber, checkIn, checkOut);
        }
        if (reservationStatus == null || paymentStatus == null || checkIn == null || checkOut == null || createdAt == null || modifiedAt == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (reservationMap.getReservation(reservationId) != null) {
            return ResultCode.DUPLICATE;
        }
        if (nextReservationId <= reservationId) {
            nextReservationId = reservationId + 1;
        }
        Reservation reservation = new Reservation(reservationId, customerId, employeeId, roomId, guestsNumber, price, reservationStatus, paymentStatus, createdAt, modifiedAt, checkIn, checkOut);
        reservationMap.putReservation(reservationId, reservation);
        return ResultCode.SUCCESS;
    }

    ResultCode deleteReservation(int reservationId) {
        if (reservationMap.getReservation(reservationId) == null) {
            return ResultCode.NOT_FOUND;
        }
        reservationMap.removeReservation(reservationId);
        return ResultCode.SUCCESS;
    }

    ReservationRead read(int reservationId) {
        if (reservationMap.getReservation(reservationId) == null) {
            return null;
        }
        Reservation reservation = reservationMap.getReservation(reservationId);
        ReservationRead readReservation = new ReservationRead(reservation.getReservationId(), reservation.getCustomerId(), reservation.getEmployeeId(), reservation.getRoomId(), reservation.getGuestsNumber(), reservation.getPrice(), reservation.getReservationStatus(), reservation.getPaymentStatus(), reservation.getCreatedAt(), reservation.getModifiedAt(), reservation.getCheckIn(), reservation.getCheckOut());
        return readReservation;
    }

    List<ReservationRead> save() {
        List<ReservationRead> reservations = new ArrayList<>();
        for (Reservation reservation : reservationMap.getReservationList()) {
            ReservationRead reservationSave = new ReservationRead(reservation.getReservationId(), reservation.getCustomerId(), reservation.getEmployeeId(), reservation.getRoomId(), reservation.getGuestsNumber(), reservation.getPrice(), reservation.getReservationStatus(), reservation.getPaymentStatus(), reservation.getCreatedAt(), reservation.getModifiedAt(), reservation.getCheckIn(), reservation.getCheckOut());
            reservations.add(reservationSave);
        }
        return reservations;
    }
}
