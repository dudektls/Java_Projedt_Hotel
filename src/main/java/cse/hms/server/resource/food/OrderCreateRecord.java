/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.food;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreateRecord(
    List<OrderItem> items, ServiceType serviceType, Integer reservationId, Integer roomId,
    LocalDateTime serviceAt, OrderStatus status, PaymentType paymentType, BigDecimal paidAmount
) {}

