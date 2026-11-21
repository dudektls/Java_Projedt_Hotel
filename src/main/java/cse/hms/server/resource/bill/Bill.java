/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.bills;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

class Bill {
    private final BillType billType;
    private final Integer reservationId;
    private final Integer customerId;
    private final Integer roomId;
    private final List<Integer> foodOrderIds;
    private final List<BillLine> lines;
    private final PaymentType paymentType;
    private final BigDecimal paidAmount;
    private final BigDecimal totalAmount;
    private final BigDecimal dueAmount;
    private final LocalDateTime createdAt;
    private final LocalDateTime modifiedAt;
    private final int id;

    Bill(BillType billType, Integer reservationId, Integer customerId, Integer roomId,
            List<Integer> foodOrderIds, List<BillLine> lines, PaymentType paymentType,
            BigDecimal paidAmount, BigDecimal totalAmount, BigDecimal dueAmount,
            LocalDateTime createdAt, LocalDateTime modifiedAt, int id){
        this.billType = billType;
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.roomId = roomId;
        this.foodOrderIds = List.copyOf(foodOrderIds);
        this.lines = List.copyOf(lines);
        this.paymentType = paymentType;
        this.paidAmount = paidAmount;
        this.totalAmount = totalAmount;
        this.dueAmount = dueAmount;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
        this.id = id;
    }

    BillType getBillType(){
        return billType;
    }
    Integer getReservationId(){
        return reservationId;
    }
    Integer getCustomerId(){
        return customerId;
    }
    Integer getRoomId(){
        return roomId;
    }
    List<Integer> getFoodOrderIds(){
        return foodOrderIds;
    }
    List<BillLine> getLines(){
        return lines;
    }
    PaymentType getPaymentType(){
        return paymentType;
    }
    BigDecimal getPaidAmount(){
        return paidAmount;
    }
    BigDecimal getTotalAmount(){
        return totalAmount;
    }
    BigDecimal getDueAmount(){
        return dueAmount;
    }
    LocalDateTime getCreatedAt(){
        return createdAt;
    }
    LocalDateTime getModifiedAt(){
        return modifiedAt;
    }
    int getId(){
        return id;
    }
}
