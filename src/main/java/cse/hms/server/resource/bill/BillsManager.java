/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.bills;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

class BillsManager {
    private final BillHashMap hashMap = new BillHashMap();
    private final Map<Integer, Integer> foodOrderToBill = new HashMap<>();
    private final Map<Integer, Integer> checkoutReservationToBill = new HashMap<>();
    private int nextId;

    BillsManager(int nextId){
        this.nextId = nextId;
    }

    BillsManager(){
        this(0);
    }

    private Bill makeBill(BillRead bill){
        return new Bill(bill.billType(), bill.reservationId(), bill.customerId(),
                bill.roomId(), bill.foodOrderIds(), bill.lines(), bill.paymentType(),
                bill.paidAmount(), bill.totalAmount(), bill.dueAmount(),
                bill.createdAt(), bill.modifiedAt(), bill.id());
    }

    private BillRead makeBillRead(Bill bill){
        return new BillRead(bill.getBillType(), bill.getReservationId(), bill.getCustomerId(),
                bill.getRoomId(), bill.getFoodOrderIds(), bill.getLines(), bill.getPaymentType(),
                bill.getPaidAmount(), bill.getTotalAmount(), bill.getDueAmount(),
                bill.getCreatedAt(), bill.getModifiedAt(), bill.getId());
    }

    private BigDecimal totalAmount(List<BillLine> lines){
        BigDecimal total = BigDecimal.ZERO;
        for(BillLine line : lines){
            total = total.add(line.amount());
        }
        return total;
    }

    private ResultCode validate(BillRead bill){
        if(bill.billType() == null || bill.foodOrderIds() == null || bill.lines() == null
                || bill.paymentType() == null || bill.paidAmount() == null
                || bill.totalAmount() == null || bill.dueAmount() == null
                || bill.createdAt() == null || bill.modifiedAt() == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(bill.id() < 0 || (bill.reservationId() != null && bill.reservationId() < 0)
                || (bill.customerId() != null && bill.customerId() < 0)
                || (bill.roomId() != null && bill.roomId() < 0)
                || bill.paidAmount().signum() < 0){
            return ResultCode.INVALID_RANGE;
        }
        if(bill.lines().isEmpty()){
            return ResultCode.INVALID_REQUEST;
        }
        Set<Integer> usedIds = new HashSet<>();
        for(Integer orderId : bill.foodOrderIds()){
            if(orderId == null || orderId < 0){
                return ResultCode.INVALID_RANGE;
            }
            if(!usedIds.add(orderId)){
                return ResultCode.DUPLICATE;
            }
        }
        for(BillLine line : bill.lines()){
            if(line == null || line.description() == null || line.description().isBlank()
                    || line.unitPrice() == null){
                return ResultCode.INVALID_REQUEST;
            }
            if(line.unitPrice().signum() < 0 || line.quantity() < 1){
                return ResultCode.INVALID_RANGE;
            }
        }
        if(bill.billType() == BillType.CHECKOUT){
            if(bill.reservationId() == null || bill.customerId() == null || bill.roomId() == null
                    || bill.paymentType() == PaymentType.ROOM_CHARGE){
                return ResultCode.INVALID_REQUEST;
            }
        } else if(bill.foodOrderIds().isEmpty()){
            return ResultCode.INVALID_REQUEST;
        }
        if(bill.paymentType() == PaymentType.ROOM_CHARGE
                && (bill.reservationId() == null || bill.roomId() == null)){
            return ResultCode.INVALID_REQUEST;
        }
        BigDecimal total = totalAmount(bill.lines());
        if(total.compareTo(bill.totalAmount()) != 0
                || total.subtract(bill.paidAmount()).compareTo(bill.dueAmount()) != 0){
            return ResultCode.INVALID_REQUEST;
        }
        if(bill.paidAmount().compareTo(total) > 0){
            return ResultCode.INVALID_RANGE;
        }
        if((bill.paymentType() == PaymentType.UNPAID || bill.paymentType() == PaymentType.ROOM_CHARGE)
                && bill.paidAmount().signum() != 0){
            return ResultCode.CONFLICT;
        }
        return ResultCode.SUCCESS;
    }

    private boolean hasDuplicateSource(BillRead bill){
        if(bill.billType() == BillType.CHECKOUT
                && checkoutReservationToBill.containsKey(bill.reservationId())){
            return true;
        }
        for(int orderId : bill.foodOrderIds()){
            if(foodOrderToBill.containsKey(orderId)){
                return true;
            }
        }
        return false;
    }

    private void addIndexes(BillRead bill){
        if(bill.billType() == BillType.CHECKOUT){
            checkoutReservationToBill.put(bill.reservationId(), bill.id());
        }
        for(int orderId : bill.foodOrderIds()){
            foodOrderToBill.put(orderId, bill.id());
        }
    }

    private void removeIndexes(BillRead bill){
        if(bill.billType() == BillType.CHECKOUT){
            checkoutReservationToBill.remove(bill.reservationId());
        }
        for(int orderId : bill.foodOrderIds()){
            foodOrderToBill.remove(orderId);
        }
    }

    private ResultRecord<BillRead> makeBillRead(BillCreateRecord bill, int id,
            LocalDateTime createdAt){
        if(bill == null || bill.foodOrderIds() == null || bill.lines() == null
                || bill.paidAmount() == null){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        for(BillLine line : bill.lines()){
            if(line == null || line.unitPrice() == null){
                return new ResultRecord<>(ResultCode.INVALID_REQUEST);
            }
        }
        for(Integer orderId : bill.foodOrderIds()){
            if(orderId == null){
                return new ResultRecord<>(ResultCode.INVALID_REQUEST);
            }
        }
        BigDecimal total = totalAmount(bill.lines());
        BillRead saved = new BillRead(bill.billType(), bill.reservationId(), bill.customerId(),
                bill.roomId(), bill.foodOrderIds(), bill.lines(), bill.paymentType(),
                bill.paidAmount(), total, total.subtract(bill.paidAmount()), createdAt,
                LocalDateTime.now(ZoneId.of("Asia/Seoul")), id);
        ResultCode result = validate(saved);
        if(result != ResultCode.SUCCESS){
            return new ResultRecord<>(result);
        }
        return new ResultRecord<>(saved);
    }

    ResultCode create(BillCreateRecord bill){
        ResultRecord<BillRead> result = makeBillRead(bill, nextId,
                LocalDateTime.now(ZoneId.of("Asia/Seoul")));
        if(!result.isSuccess()){
            return result.code();
        }
        BillRead saved = result.object();
        if(hasDuplicateSource(saved)){
            return ResultCode.DUPLICATE;
        }
        hashMap.putBill(makeBill(saved));
        addIndexes(saved);
        nextId++;
        return ResultCode.SUCCESS;
    }

    ResultCode load(BillRead bill){
        if(bill == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultCode result = validate(bill);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        if(hashMap.getBill(bill.id()) != null || hasDuplicateSource(bill)){
            return ResultCode.DUPLICATE;
        }
        hashMap.putBill(makeBill(bill));
        addIndexes(bill);
        if(nextId <= bill.id()){
            nextId = bill.id() + 1;
        }
        return ResultCode.SUCCESS;
    }

    ResultRecord<BillRead> read(int id){
        Bill bill = hashMap.getBill(id);
        if(bill == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(makeBillRead(bill));
    }

    ResultCode update(int id, BillCreateRecord bill){
        if(bill == null){
            return ResultCode.INVALID_REQUEST;
        }
        Bill oldStored = hashMap.getBill(id);
        if(oldStored == null){
            return ResultCode.NOT_FOUND;
        }
        BillRead oldBill = makeBillRead(oldStored);
        if(oldBill.paidAmount().signum() > 0){
            if(bill.paidAmount() == null
                    || bill.paidAmount().compareTo(oldBill.paidAmount()) < 0){
                return ResultCode.CONFLICT;
            }
            if(bill.paymentType() != oldBill.paymentType()){
                if(oldBill.paymentType() != PaymentType.PREPAID
                        || bill.paidAmount().compareTo(oldBill.paidAmount()) <= 0
                        || bill.paymentType() == PaymentType.UNPAID
                        || bill.paymentType() == PaymentType.ROOM_CHARGE
                        || bill.paymentType() == PaymentType.PREPAID){
                    return ResultCode.CONFLICT;
                }
            }
        }
        if(oldBill.billType() != bill.billType()
                || !Objects.equals(oldBill.reservationId(), bill.reservationId())
                || !Objects.equals(oldBill.customerId(), bill.customerId())
                || !Objects.equals(oldBill.roomId(), bill.roomId())
                || !Objects.equals(oldBill.foodOrderIds(), bill.foodOrderIds())
                || !Objects.equals(oldBill.lines(), bill.lines())){
            return ResultCode.CONFLICT;
        }
        ResultRecord<BillRead> result = makeBillRead(bill, id, oldBill.createdAt());
        if(!result.isSuccess()){
            return result.code();
        }
        hashMap.putBill(makeBill(result.object()));
        return ResultCode.SUCCESS;
    }

    ResultCode delete(int id){
        Bill stored = hashMap.getBill(id);
        if(stored == null){
            return ResultCode.NOT_FOUND;
        }
        BillRead bill = makeBillRead(stored);
        if(bill.paidAmount().signum() > 0){
            return ResultCode.FORBIDDEN;
        }
        hashMap.removeBill(id);
        removeIndexes(bill);
        return ResultCode.SUCCESS;
    }

    ResultRecord<List<BillRead>> searchByReservationId(int reservationId){
        List<BillRead> result = new ArrayList<>();
        for(Bill stored : hashMap.getBillList()){
            BillRead bill = makeBillRead(stored);
            if(bill.reservationId() != null && bill.reservationId() == reservationId){
                result.add(bill);
            }
        }
        if(result.isEmpty()){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(result);
    }

    ResultRecord<List<BillRead>> searchByRoomId(int roomId){
        List<BillRead> result = new ArrayList<>();
        for(Bill stored : hashMap.getBillList()){
            BillRead bill = makeBillRead(stored);
            if(bill.roomId() != null && bill.roomId() == roomId){
                result.add(bill);
            }
        }
        if(result.isEmpty()){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(result);
    }

    ResultRecord<List<BillRead>> saves(){
        List<BillRead> result = new ArrayList<>();
        for(Bill bill : hashMap.getBillList()){
            result.add(makeBillRead(bill));
        }
        return new ResultRecord<>(result);
    }

    Class<BillRead> type(){
        return BillRead.class;
    }

    int getNextId(){
        return nextId;
    }
}

