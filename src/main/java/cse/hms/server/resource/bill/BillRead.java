/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.bills;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BillRead(
    BillType billType, Integer reservationId, Integer customerId, Integer roomId,
    List<Integer> foodOrderIds, List<BillLine> lines, PaymentType paymentType,
    BigDecimal paidAmount, BigDecimal totalAmount, BigDecimal dueAmount,
    LocalDateTime createdAt, LocalDateTime modifiedAt, int id
) {
    public BillRead {
        foodOrderIds = List.copyOf(foodOrderIds);
        lines = List.copyOf(lines);
    }
}

