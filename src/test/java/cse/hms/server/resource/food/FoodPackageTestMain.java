/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class FoodPackageTest {

    @Test
    void foodOrdersKeepPriceAndIdAfterMenuChange(){
        FoodAPI api = new FoodAPI(3, 7);
        assertEquals(ResultCode.SUCCESS, api.create(new FoodCreateRecord("Meal", "Restaurant",
                new BigDecimal("20"), new BigDecimal("20"), null, true)));
        assertEquals(ResultCode.DUPLICATE, api.create(new FoodCreateRecord(" meal ", "restaurant",
                new BigDecimal("20"), new BigDecimal("20"), null, true)));
        LocalDateTime time = LocalDateTime.of(2026, 11, 21, 12, 0);
        assertEquals(ResultCode.SUCCESS, api.createOrder(new OrderCreateRecord(List.of(),
                ServiceType.RESTAURANT, null, null, time, OrderStatus.RESERVED,
                PaymentType.UNDECIDED, BigDecimal.ZERO)));
        assertEquals(ResultCode.SUCCESS, api.deleteOrder(7));
        assertEquals(ResultCode.SUCCESS, api.createOrder(new OrderCreateRecord(
                List.of(new OrderItem(3, 2)), ServiceType.RESTAURANT, null, null, time,
                OrderStatus.SERVED, PaymentType.CASH, new BigDecimal("40"))));
        assertEquals(ResultCode.SUCCESS, api.update(3, new FoodCreateRecord("Meal", "Restaurant",
                new BigDecimal("20"), new BigDecimal("25"), "price change", true)));
        OrderRead order = success(api.readOrder(8));
        assertEquals(0, order.totalAmount().compareTo(new BigDecimal("40")));
        assertEquals(9, api.getNextOrderId());
        FoodAPI loaded = new FoodAPI();
        assertEquals(ResultCode.SUCCESS, loaded.loadOrder(order));
        assertEquals(order, success(loaded.readOrder(8)));
        assertEquals(9, loaded.getNextOrderId());
    }

    @Test
    void ordersRejectBadItemsAndKeepServedOrders(){
        FoodAPI api = new FoodAPI();
        assertEquals(ResultCode.SUCCESS, api.create(new FoodCreateRecord("Meal", "Restaurant",
                BigDecimal.TEN, BigDecimal.TEN, null, true)));
        assertEquals(ResultCode.SUCCESS, api.create(new FoodCreateRecord("Unavailable", "Restaurant",
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        LocalDateTime time = LocalDateTime.of(2026, 11, 21, 12, 0);
        assertEquals(ResultCode.NOT_FOUND, api.createOrder(new OrderCreateRecord(
                List.of(new OrderItem(99, 1)), ServiceType.RESTAURANT, null, null,
                time, OrderStatus.SERVED, PaymentType.CASH, BigDecimal.TEN)));
        assertEquals(ResultCode.INVALID_RANGE, api.createOrder(new OrderCreateRecord(
                List.of(new OrderItem(0, 0)), ServiceType.RESTAURANT, null, null,
                time, OrderStatus.SERVED, PaymentType.CASH, BigDecimal.ZERO)));
        assertEquals(ResultCode.DUPLICATE, api.createOrder(new OrderCreateRecord(
                List.of(new OrderItem(0, 1), new OrderItem(0, 1)), ServiceType.RESTAURANT,
                null, null, time, OrderStatus.SERVED, PaymentType.CASH,
                new BigDecimal("20"))));
        assertEquals(ResultCode.CONFLICT, api.createOrder(new OrderCreateRecord(
                List.of(new OrderItem(1, 1)), ServiceType.RESTAURANT, null, null,
                time, OrderStatus.SERVED, PaymentType.CASH, BigDecimal.TEN)));
        assertEquals(0, api.getNextOrderId());

        OrderCreateRecord reserved = new OrderCreateRecord(List.of(),
                ServiceType.RESTAURANT, null, null, time, OrderStatus.RESERVED,
                PaymentType.UNDECIDED, BigDecimal.ZERO);
        assertEquals(ResultCode.SUCCESS, api.createOrder(reserved));
        assertEquals(ResultCode.INVALID_RANGE, api.updateOrder(0, new OrderCreateRecord(
                List.of(new OrderItem(0, 1)), ServiceType.RESTAURANT, null, null,
                time, OrderStatus.SERVED, PaymentType.CASH, BigDecimal.ZERO)));
        assertEquals(OrderStatus.RESERVED, success(api.readOrder(0)).status());
        OrderCreateRecord served = new OrderCreateRecord(List.of(new OrderItem(0, 1)),
                ServiceType.RESTAURANT, null, null, time, OrderStatus.SERVED,
                PaymentType.CASH, BigDecimal.TEN);
        assertEquals(ResultCode.SUCCESS, api.updateOrder(0, served));
        assertEquals(ResultCode.CONFLICT, api.updateOrder(0, reserved));
        assertEquals(ResultCode.CONFLICT, api.deleteOrder(0));
        assertEquals(OrderStatus.SERVED, success(api.readOrder(0)).status());
    }

    private static <T> T success(ResultRecord<T> result){
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}
