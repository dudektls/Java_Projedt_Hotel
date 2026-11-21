/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 18.
 */
class Reservation {
    private final int reservationId;
    private final int customerId;
    private final int employeeId;
    private final int roomId;
    private final int guestsNumber;
    private final String creditNumber;
    private final BigDecimal price;
    private final ReservationStatus reservationStatus;
    private final PaymentStatus paymentStatus;
    private final LocalDateTime createdAt;
    private final LocalDateTime modifiedAt;
    private final LocalDateTime expectedCheckIn;
    private final LocalDateTime expectedCheckOut;
    private final LocalDateTime checkIn;
    private final LocalDateTime checkOut;

    Reservation(LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut, int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, String creditNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime createdAt, LocalDateTime modifiedAt, LocalDateTime checkIn, LocalDateTime checkOut) {
        this.expectedCheckIn = expectedCheckIn;
        this.expectedCheckOut = expectedCheckOut;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.roomId = roomId;
        this.guestsNumber = guestsNumber;
        this.creditNumber = creditNumber;
        this.price = price;
        this.reservationStatus = reservationStatus;
        this.paymentStatus = paymentStatus;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }
    
    Reservation(LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut, int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, String creditNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut) {
        this.expectedCheckIn = expectedCheckIn;
        this.expectedCheckOut = expectedCheckOut;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.roomId = roomId;
        this.guestsNumber = guestsNumber;
        this.creditNumber = creditNumber;
        this.price = price;
        this.reservationStatus = reservationStatus;
        this.paymentStatus = paymentStatus;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.createdAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        this.modifiedAt = this.createdAt;
    }

    Reservation(LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut, int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, String creditNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime createdAt, LocalDateTime checkIn, LocalDateTime checkOut) {
        this.expectedCheckIn = expectedCheckIn;
        this.expectedCheckOut = expectedCheckOut;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.roomId = roomId;
        this.guestsNumber = guestsNumber;
        this.creditNumber = creditNumber;
        this.price = price;
        this.reservationStatus = reservationStatus;
        this.paymentStatus = paymentStatus;
        this.createdAt = createdAt;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.modifiedAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }

    int getReservationId() {
        return reservationId;
    }

    int getCustomerId() {
        return customerId;
    }

    int getEmployeeId() {
        return employeeId;
    }

    int getRoomId() {
        return roomId;
    }

    int getGuestsNumber() {
        return guestsNumber;
    }
    
    String getCreditNumber(){
        return creditNumber;
    }

    BigDecimal getPrice() {
        return price;
    }

    ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    LocalDateTime getCreatedAt() {
        return createdAt;
    }

    LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    LocalDateTime getCheckIn() {
        return checkIn;
    }

    LocalDateTime getCheckOut() {
        return checkOut;
    }
       
    LocalDateTime getExpectedCheckIn(){
        return expectedCheckIn;
    }
    
    LocalDateTime getExpectedCheckOut(){
        return expectedCheckOut;
    }
}
