/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import cse.hms.server.resource.food.FoodCreateRecord;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.food.OrderItem;
import cse.hms.server.resource.food.OrderStatus;
import cse.hms.server.resource.food.PaymentType;
import cse.hms.server.resource.food.ServiceType;
import cse.hms.server.resource.reservation.PaymentStatus;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResourceAPIPackageTest {

    @TempDir
    Path directory;

    private ResourceAPI resource() throws IOException {
        return new ResourceAPI(directory.resolve("datas"), directory.resolve("keys"),
                directory.resolve("missing.env"));
    }

    private void setup(ResourceAPI api, PaymentStatus paymentStatus){
        assertEquals(ResultCode.SUCCESS, api.getRoomapi().create(new RoomCreateRecord(101,
                new BigDecimal("100"), new BigDecimal("100"), null, false)));
        assertEquals(ResultCode.SUCCESS, api.getFoodapi().create(new FoodCreateRecord("Meal",
                "Restaurant", new BigDecimal("20"), new BigDecimal("20"), null, true)));
        LocalDateTime in = LocalDateTime.of(2026, 11, 21, 12, 0);
        assertEquals(ResultCode.SUCCESS, api.getReservationapi().create(
                new ReservationCreateRecord(0, 0, 0, 1, null, new BigDecimal("100"),
                        ReservationStatus.RESERVED, paymentStatus, in, in.plusDays(1),
                        in, in.plusDays(1))));
        assertEquals(ResultCode.SUCCESS, api.checkIn(0));
    }

    private OrderCreateRecord roomOrder(OrderStatus status, PaymentType paymentType){
        LocalDateTime time = LocalDateTime.of(2026, 11, 21, 13, 0);
        List<OrderItem> items = status == OrderStatus.RESERVED
                ? List.of() : List.of(new OrderItem(0, 1));
        return new OrderCreateRecord(items, ServiceType.ROOM_SERVICE, 0, 0,
                time, status, paymentType, BigDecimal.ZERO);
    }

    @Test
    void reusesExistingPrepaidBillAndRestoresEverything() throws IOException {
        ResourceAPI api = resource();
        setup(api, PaymentStatus.PAID);
        assertEquals(ResultCode.SUCCESS, api.createFoodOrder(
                roomOrder(OrderStatus.RESERVED, PaymentType.UNDECIDED)));
        assertEquals(ResultCode.SUCCESS, api.updateFoodOrder(0,
                roomOrder(OrderStatus.SERVED, PaymentType.ROOM_CHARGE)));
        assertEquals(ResultCode.SUCCESS, api.createCheckoutBill(0));
        assertEquals(ResultCode.SUCCESS, api.save());

        ResourceAPI toCheckout = resource();
        assertEquals(ResultCode.SUCCESS, toCheckout.checkOut(0));
        assertEquals(1, toCheckout.getBillsapi().getNextId());
        assertFalse(toCheckout.getRoomapi().read(0).object().occupied());
        assertEquals(0, toCheckout.getBillsapi().read(0).object().dueAmount()
                .compareTo(new BigDecimal("20")));
        assertEquals(ResultCode.SUCCESS, toCheckout.save());

        ResourceAPI loaded = resource();
        assertEquals(ReservationStatus.CHECKED_OUT,
                loaded.getReservationapi().read(0).object().reservationStatus());
        assertFalse(loaded.getRoomapi().read(0).object().occupied());
        assertEquals(1, loaded.getMetaData().foodOrderNextId());
        assertEquals(1, loaded.getMetaData().billsNextId());
    }

    @Test
    void staleBillDoesNotChangeCheckOutState() throws IOException {
        ResourceAPI api = resource();
        setup(api, PaymentStatus.UNPAID);
        assertEquals(ResultCode.SUCCESS, api.createCheckoutBill(0));
        assertEquals(ResultCode.SUCCESS, api.createFoodOrder(
                roomOrder(OrderStatus.SERVED, PaymentType.ROOM_CHARGE)));
        assertEquals(ResultCode.CONFLICT, api.checkOut(0));
        assertEquals(ReservationStatus.CHECKED_IN,
                api.getReservationapi().read(0).object().reservationStatus());
        assertTrue(api.getRoomapi().read(0).object().occupied());
    }

    @Test
    void saveReturnsStorageErrorWhenDataPathCannotBeCreated() throws IOException {
        ResourceAPI api = resource();
        Files.writeString(directory.resolve("datas"), "file", StandardCharsets.UTF_8);
        assertEquals(ResultCode.STORAGE_ERROR, api.save());
    }

    @Test
    void checkOutCreatesBillAndDoesNotRepeatIt() throws IOException {
        ResourceAPI api = resource();
        setup(api, PaymentStatus.UNPAID);
        assertEquals(ResultCode.SUCCESS, api.checkOut(0));
        assertEquals(ReservationStatus.CHECKED_OUT,
                api.getReservationapi().read(0).object().reservationStatus());
        assertFalse(api.getRoomapi().read(0).object().occupied());
        assertEquals(0, api.getBillsapi().read(0).object().totalAmount()
                .compareTo(new BigDecimal("100")));
        assertEquals(ResultCode.CONFLICT, api.checkOut(0));
        assertEquals(1, api.getBillsapi().getNextId());
        assertEquals(ResultCode.SUCCESS, api.save());

        ResourceAPI loaded = resource();
        assertEquals(ReservationStatus.CHECKED_OUT,
                loaded.getReservationapi().read(0).object().reservationStatus());
        assertFalse(loaded.getRoomapi().read(0).object().occupied());
        assertEquals(1, loaded.getMetaData().billsNextId());
    }

    @Test
    void checkInRejectsOccupiedRoomWithoutChangingReservation() throws IOException {
        ResourceAPI api = resource();
        setup(api, PaymentStatus.UNPAID);
        LocalDateTime in = LocalDateTime.of(2026, 11, 22, 12, 0);
        assertEquals(ResultCode.SUCCESS, api.getReservationapi().create(
                new ReservationCreateRecord(1, 0, 0, 1, null, new BigDecimal("100"),
                        ReservationStatus.RESERVED, PaymentStatus.UNPAID, in,
                        in.plusDays(1), in, in.plusDays(1))));

        assertEquals(ResultCode.NOT_FOUND, api.checkIn(99));
        assertEquals(ResultCode.CONFLICT, api.checkIn(0));
        assertEquals(ResultCode.CONFLICT, api.checkIn(1));
        assertEquals(ReservationStatus.RESERVED,
                api.getReservationapi().read(1).object().reservationStatus());
        assertTrue(api.getRoomapi().read(0).object().occupied());
        assertEquals(ResultCode.NOT_FOUND, api.checkOut(99));
    }

    @Test
    void roomServiceNeedsMatchingCheckedInReservation() throws IOException {
        ResourceAPI api = resource();
        assertEquals(ResultCode.SUCCESS, api.getRoomapi().create(new RoomCreateRecord(101,
                new BigDecimal("100"), new BigDecimal("100"), null, false)));
        assertEquals(ResultCode.SUCCESS, api.getFoodapi().create(new FoodCreateRecord("Meal",
                "Restaurant", new BigDecimal("20"), new BigDecimal("20"), null, true)));
        LocalDateTime in = LocalDateTime.of(2026, 11, 21, 12, 0);
        assertEquals(ResultCode.SUCCESS, api.getReservationapi().create(
                new ReservationCreateRecord(0, 0, 0, 1, null, new BigDecimal("100"),
                        ReservationStatus.RESERVED, PaymentStatus.UNPAID, in,
                        in.plusDays(1), in, in.plusDays(1))));
        OrderCreateRecord order = roomOrder(OrderStatus.SERVED, PaymentType.ROOM_CHARGE);
        assertEquals(ResultCode.CONFLICT, api.createFoodOrder(order));
        assertEquals(ResultCode.NOT_FOUND, api.createFoodOrder(new OrderCreateRecord(
                order.items(), order.serviceType(), 99, 0, order.serviceAt(),
                order.status(), order.paymentType(), order.paidAmount())));
        assertEquals(ResultCode.CONFLICT, api.createFoodOrder(new OrderCreateRecord(
                order.items(), order.serviceType(), 0, 1, order.serviceAt(),
                order.status(), order.paymentType(), order.paidAmount())));
        assertEquals(0, api.getFoodapi().getNextOrderId());

        assertEquals(ResultCode.SUCCESS, api.checkIn(0));
        assertEquals(ResultCode.SUCCESS, api.createFoodOrder(order));
        assertEquals(ResultCode.CONFLICT, api.createMealBill(0));
    }

    @Test
    void mealBillUsesServedOrderAndCannotBillTwice() throws IOException {
        ResourceAPI api = resource();
        assertEquals(ResultCode.SUCCESS, api.getFoodapi().create(new FoodCreateRecord("Meal",
                "Restaurant", new BigDecimal("20"), new BigDecimal("20"), null, true)));
        LocalDateTime time = LocalDateTime.of(2026, 11, 21, 13, 0);
        OrderCreateRecord order = new OrderCreateRecord(List.of(new OrderItem(0, 2)),
                ServiceType.RESTAURANT, null, null, time, OrderStatus.SERVED,
                PaymentType.CASH, new BigDecimal("40"));
        assertEquals(ResultCode.NOT_FOUND, api.createMealBill(0));
        assertEquals(ResultCode.SUCCESS, api.createFoodOrder(order));
        assertEquals(ResultCode.SUCCESS, api.createMealBill(0));
        assertEquals(ResultCode.DUPLICATE, api.createMealBill(0));
        assertEquals(0, api.getBillsapi().read(0).object().dueAmount().signum());
        assertEquals(List.of(0), api.getBillsapi().read(0).object().foodOrderIds());
        assertEquals(ResultCode.CONFLICT, api.updateFoodOrder(0, order));
        assertEquals(ResultCode.SUCCESS, api.save());

        ResourceAPI loaded = resource();
        assertEquals(1, loaded.getMetaData().foodOrderNextId());
        assertEquals(1, loaded.getMetaData().billsNextId());
        assertEquals(ResultCode.DUPLICATE, loaded.createMealBill(0));
    }

    @Test
    void employeePasswordKeySurvivesRestartAndMissingKeyStopsLoad() throws IOException {
        ResourceAPI api = resource();
        assertEquals(ResultCode.SUCCESS, api.getEmployeeapi().create(
                new EmployeeCreateRecord("secret", "staff", "Kim", "Mina", false)));
        assertEquals(ResultCode.SUCCESS, api.save());
        assertEquals(ResultCode.SUCCESS,
                resource().getEmployeeapi().login("staff", "secret").code());

        Path keyPath = directory.resolve("keys/password.key");
        Files.delete(keyPath);
        assertThrows(IOException.class, this::resource);
        assertFalse(Files.exists(keyPath));
    }
}
