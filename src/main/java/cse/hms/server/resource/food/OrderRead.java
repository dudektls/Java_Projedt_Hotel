/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.food;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderRead(
    List<OrderLine> lines, ServiceType serviceType, Integer reservationId, Integer roomId,
    LocalDateTime serviceAt, OrderStatus status, PaymentType paymentType,
    BigDecimal totalAmount, BigDecimal paidAmount, LocalDateTime createdAt,
    LocalDateTime modifiedAt, int id
) {
    public OrderRead {
        lines = List.copyOf(lines);
    }
}

