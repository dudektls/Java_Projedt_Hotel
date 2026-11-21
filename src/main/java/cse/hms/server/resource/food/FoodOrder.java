/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

class FoodOrder {
    private final List<OrderLine> lines;
    private final ServiceType serviceType;
    private final Integer reservationId;
    private final Integer roomId;
    private final LocalDateTime serviceAt;
    private final OrderStatus status;
    private final PaymentType paymentType;
    private final BigDecimal totalAmount;
    private final BigDecimal paidAmount;
    private final LocalDateTime createdAt;
    private final LocalDateTime modifiedAt;
    private final int id;

    FoodOrder(List<OrderLine> lines, ServiceType serviceType, Integer reservationId,
            Integer roomId, LocalDateTime serviceAt, OrderStatus status,
            PaymentType paymentType, BigDecimal totalAmount, BigDecimal paidAmount,
            LocalDateTime createdAt, LocalDateTime modifiedAt, int id){
        this.lines = List.copyOf(lines);
        this.serviceType = serviceType;
        this.reservationId = reservationId;
        this.roomId = roomId;
        this.serviceAt = serviceAt;
        this.status = status;
        this.paymentType = paymentType;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
        this.id = id;
    }

    List<OrderLine> getLines(){
        return lines;
    }
    ServiceType getServiceType(){
        return serviceType;
    }
    Integer getReservationId(){
        return reservationId;
    }
    Integer getRoomId(){
        return roomId;
    }
    LocalDateTime getServiceAt(){
        return serviceAt;
    }
    OrderStatus getStatus(){
        return status;
    }
    PaymentType getPaymentType(){
        return paymentType;
    }
    BigDecimal getTotalAmount(){
        return totalAmount;
    }
    BigDecimal getPaidAmount(){
        return paidAmount;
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
