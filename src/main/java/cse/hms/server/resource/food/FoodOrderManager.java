/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class FoodOrderManager {
    private final FoodOrderArrayList orderList = new FoodOrderArrayList();
    private final FoodManager foodManager;
    private int nextOrderId;

    FoodOrderManager(FoodManager foodManager, int nextOrderId){
        this.foodManager = foodManager;
        this.nextOrderId = nextOrderId;
    }

    int getNextOrderId(){
        return nextOrderId;
    }

    private FoodOrder makeOrder(OrderRead order){
        return new FoodOrder(order.lines(), order.serviceType(), order.reservationId(),
                order.roomId(), order.serviceAt(), order.status(), order.paymentType(),
                order.totalAmount(), order.paidAmount(), order.createdAt(),
                order.modifiedAt(), order.id());
    }

    private OrderRead makeOrderRead(FoodOrder order){
        return new OrderRead(order.getLines(), order.getServiceType(), order.getReservationId(),
                order.getRoomId(), order.getServiceAt(), order.getStatus(), order.getPaymentType(),
                order.getTotalAmount(), order.getPaidAmount(), order.getCreatedAt(),
                order.getModifiedAt(), order.getId());
    }

    private ResultRecord<List<OrderLine>> makeLines(List<OrderItem> items){
        if(items == null){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        List<OrderLine> lines = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();
        for(OrderItem item : items){
            if(item == null){
                return new ResultRecord<>(ResultCode.INVALID_REQUEST);
            }
            if(item.foodId() < 0 || item.quantity() < 1){
                return new ResultRecord<>(ResultCode.INVALID_RANGE);
            }
            if(!usedIds.add(item.foodId())){
                return new ResultRecord<>(ResultCode.DUPLICATE);
            }
            ResultRecord<FoodRead> foodResult = foodManager.read(item.foodId());
            if(!foodResult.isSuccess()){
                return new ResultRecord<>(foodResult.code());
            }
            FoodRead food = foodResult.object();
            if(!food.available()){
                return new ResultRecord<>(ResultCode.CONFLICT);
            }
            lines.add(new OrderLine(food.id(), food.name(), food.price(), item.quantity()));
        }
        return new ResultRecord<>(lines);
    }

    private BigDecimal totalAmount(List<OrderLine> lines){
        BigDecimal total = BigDecimal.ZERO;
        for(OrderLine line : lines){
            total = total.add(line.amount());
        }
        return total;
    }

    private ResultCode validateOrder(OrderRead order){
        if(order.lines() == null || order.serviceType() == null || order.serviceAt() == null
                || order.status() == null || order.paymentType() == null || order.totalAmount() == null
                || order.paidAmount() == null || order.createdAt() == null || order.modifiedAt() == null){
            return ResultCode.INVALID_REQUEST;
        }
        if((order.reservationId() != null && order.reservationId() < 0)
                || (order.roomId() != null && order.roomId() < 0)
                || order.paidAmount().signum() < 0 || order.id() < 0){
            return ResultCode.INVALID_RANGE;
        }
        if(order.serviceType() == ServiceType.ROOM_SERVICE
                && (order.reservationId() == null || order.roomId() == null)){
            return ResultCode.INVALID_REQUEST;
        }
        for(OrderLine line : order.lines()){
            if(line == null || line.name() == null || line.name().isBlank() || line.unitPrice() == null){
                return ResultCode.INVALID_REQUEST;
            }
            if(line.foodId() < 0 || line.quantity() < 1 || line.unitPrice().signum() < 0){
                return ResultCode.INVALID_RANGE;
            }
        }
        if(order.totalAmount().compareTo(totalAmount(order.lines())) != 0){
            return ResultCode.INVALID_REQUEST;
        }
        if(order.status() != OrderStatus.SERVED){
            if(order.paymentType() != PaymentType.UNDECIDED || order.paidAmount().signum() != 0){
                return ResultCode.CONFLICT;
            }
        } else if(order.lines().isEmpty() || order.paymentType() == PaymentType.UNDECIDED){
            return ResultCode.INVALID_REQUEST;
        } else if(order.paymentType() == PaymentType.ROOM_CHARGE){
            if(order.roomId() == null || order.reservationId() == null || order.paidAmount().signum() != 0){
                return ResultCode.INVALID_REQUEST;
            }
        } else if(order.paidAmount().compareTo(order.totalAmount()) != 0){
            return ResultCode.INVALID_RANGE;
        }
        return ResultCode.SUCCESS;
    }

    ResultCode createOrder(OrderCreateRecord order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultRecord<List<OrderLine>> linesResult = makeLines(order.items());
        if(!linesResult.isSuccess()){
            return linesResult.code();
        }
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        List<OrderLine> lines = linesResult.object();
        OrderRead saved = new OrderRead(lines, order.serviceType(), order.reservationId(),
                order.roomId(), order.serviceAt(), order.status(), order.paymentType(),
                totalAmount(lines), order.paidAmount(), now, now, nextOrderId);
        ResultCode result = validateOrder(saved);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        orderList.putOrder(makeOrder(saved));
        nextOrderId++;
        return ResultCode.SUCCESS;
    }

    ResultCode loadOrder(OrderRead order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultCode result = validateOrder(order);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        if(orderList.getOrder(order.id()) != null){
            return ResultCode.DUPLICATE;
        }
        orderList.putOrder(makeOrder(order));
        if(nextOrderId <= order.id()){
            nextOrderId = order.id() + 1;
        }
        return ResultCode.SUCCESS;
    }

    ResultRecord<OrderRead> readOrder(int id){
        FoodOrder order = orderList.getOrder(id);
        if(order == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(makeOrderRead(order));
    }

    ResultCode updateOrder(int id, OrderCreateRecord order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        FoodOrder oldOrder = orderList.getOrder(id);
        if(oldOrder == null){
            return ResultCode.NOT_FOUND;
        }
        if(oldOrder.getStatus() != OrderStatus.RESERVED){
            return ResultCode.CONFLICT;
        }
        ResultRecord<List<OrderLine>> linesResult = makeLines(order.items());
        if(!linesResult.isSuccess()){
            return linesResult.code();
        }
        List<OrderLine> lines = linesResult.object();
        OrderRead saved = new OrderRead(lines, order.serviceType(), order.reservationId(),
                order.roomId(), order.serviceAt(), order.status(), order.paymentType(),
                totalAmount(lines), order.paidAmount(), oldOrder.getCreatedAt(),
                LocalDateTime.now(ZoneId.of("Asia/Seoul")), id);
        ResultCode result = validateOrder(saved);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        orderList.putOrder(makeOrder(saved));
        return ResultCode.SUCCESS;
    }

    ResultCode deleteOrder(int id){
        FoodOrder order = orderList.getOrder(id);
        if(order == null){
            return ResultCode.NOT_FOUND;
        }
        if(order.getStatus() == OrderStatus.SERVED){
            return ResultCode.CONFLICT;
        }
        orderList.removeOrder(id);
        return ResultCode.SUCCESS;
    }

    ResultRecord<List<OrderRead>> searchOrdersByReservationId(int reservationId){
        List<OrderRead> result = new ArrayList<>();
        for(FoodOrder order : orderList.getOrderList()){
            if(order.getReservationId() != null && order.getReservationId() == reservationId){
                result.add(makeOrderRead(order));
            }
        }
        if(result.isEmpty()){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(result);
    }

    ResultRecord<List<OrderRead>> saveOrders(){
        List<OrderRead> result = new ArrayList<>();
        for(FoodOrder order : orderList.getOrderList()){
            result.add(makeOrderRead(order));
        }
        return new ResultRecord<>(result);
    }

    Class<OrderRead> orderType(){
        return OrderRead.class;
    }
}
