/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author namgyumo
 */
public record ReservationRead(
    int reservationId, 
    int customerId, 
    int employeeId, 
    int roomId, 
    int guestsNumber, 
    String creditNumber,
    BigDecimal price, 
    ReservationStatus reservationStatus, 
    PaymentStatus paymentStatus, 
    LocalDateTime createdAt, 
    LocalDateTime modifiedAt, 
    LocalDateTime checkIn, 
    LocalDateTime checkOut,
    LocalDateTime expectedCheckIn,
    LocalDateTime expectedCheckOut
) {}
