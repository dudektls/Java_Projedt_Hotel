/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.food.FoodAPI;
import cse.hms.server.resource.food.FoodCreateRecord;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.food.OrderItem;
import cse.hms.server.resource.food.OrderStatus;
import cse.hms.server.resource.food.PaymentType;
import cse.hms.server.resource.food.ServiceType;
import cse.hms.server.resource.iomanager.IOManagerAPI;
import cse.hms.server.resource.policy.PolicyAPI;
import cse.hms.server.resource.policy.PolicyRead;
import cse.hms.server.resource.room.RoomAPI;
import cse.hms.server.resource.room.RoomCreateRecord;
import cse.hms.server.resource.room.RoomRead;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DataMoveManagerPackageTest {

    @TempDir
    Path directory;

    private DataMoveManager manager() throws IOException {
        return new DataMoveManager(new IOManagerAPI(directory.resolve("datas"),
                directory.resolve("keys"), directory.resolve("missing.env")));
    }

    @Test
    void savesAndLoadsResourcesOrdersPolicyAndMetaData() throws IOException {
        DataMoveManager move = manager();
        RoomAPI rooms = new RoomAPI();
        FoodAPI food = new FoodAPI();
        assertEquals(ResultCode.SUCCESS, rooms.create(new RoomCreateRecord(101,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(ResultCode.SUCCESS, food.create(new FoodCreateRecord("Meal",
                "Restaurant", BigDecimal.TEN, BigDecimal.TEN, null, true)));
        LocalDateTime time = LocalDateTime.of(2026, 11, 21, 12, 0);
        assertEquals(ResultCode.SUCCESS, food.createOrder(new OrderCreateRecord(
                List.of(new OrderItem(0, 2)), ServiceType.RESTAURANT, null, null,
                time, OrderStatus.SERVED, PaymentType.CASH, new BigDecimal("20"))));
        PolicyRead policy = new PolicyAPI().read();
        MetaDatas metaData = new MetaDatas(1, 2, 3, 4, 5, 6, 7);
        assertEquals(ResultCode.SUCCESS, move.save(rooms));
        assertEquals(ResultCode.SUCCESS, move.save(food));
        assertEquals(ResultCode.SUCCESS, move.saveOrders(food));
        assertEquals(ResultCode.SUCCESS, move.save(policy));
        assertEquals(ResultCode.SUCCESS, move.save(metaData));

        DataMoveManager loadedMove = manager();
        RoomAPI loadedRooms = new RoomAPI();
        FoodAPI loadedFood = new FoodAPI();
        PolicyAPI loadedPolicy = new PolicyAPI();
        assertEquals(ResultCode.SUCCESS, loadedMove.load(loadedRooms));
        assertEquals(ResultCode.SUCCESS, loadedMove.load(loadedFood));
        assertEquals(ResultCode.SUCCESS, loadedMove.loadOrders(loadedFood));
        assertEquals(ResultCode.SUCCESS, loadedMove.loadPolicy(loadedPolicy));
        assertEquals(rooms.read(0).object(), loadedRooms.read(0).object());
        assertEquals(food.read(0).object(), loadedFood.read(0).object());
        assertEquals(food.readOrder(0).object(), loadedFood.readOrder(0).object());
        assertEquals(policy, loadedPolicy.read());
        assertEquals(metaData, loadedMove.loadMetaData());
        assertEquals(1, loadedRooms.getNextId());
        assertEquals(1, loadedFood.getNextOrderId());
    }

    @Test
    void emptyStorageAndInvalidRequestsHaveExpectedResults() throws IOException {
        DataMoveManager move = manager();
        assertNull(move.loadMetaData());
        assertEquals(ResultCode.SUCCESS, move.load(new RoomAPI()));
        assertEquals(ResultCode.SUCCESS, move.loadOrders(new FoodAPI()));
        assertEquals(ResultCode.SUCCESS, move.loadPolicy(new PolicyAPI()));
        assertEquals(ResultCode.INVALID_REQUEST, move.save((RoomAPI) null));
        assertEquals(ResultCode.INVALID_REQUEST, move.load((RoomAPI) null));
        assertEquals(ResultCode.INVALID_REQUEST, move.saveOrders(null));
        assertEquals(ResultCode.INVALID_REQUEST, move.loadOrders(null));
        assertEquals(ResultCode.INVALID_REQUEST, move.loadPolicy(null));
        assertEquals(ResultCode.INVALID_REQUEST, move.save((MetaDatas) null));
        assertEquals(ResultCode.INVALID_REQUEST, move.save((PolicyRead) null));
    }

    @Test
    void duplicateSavedResourceIsReportedDuringLoad() throws IOException {
        DataMoveManager move = manager();
        RoomRead room = new RoomRead(101, BigDecimal.TEN, BigDecimal.TEN,
                null, false, 0);
        assertEquals(ResultCode.SUCCESS, new IOManagerAPI(directory.resolve("datas"),
                directory.resolve("keys"), directory.resolve("missing.env"))
                .save(RoomRead.class, List.of(room, room)));
        RoomAPI loaded = new RoomAPI();
        assertEquals(ResultCode.DUPLICATE, move.load(loaded));
        assertEquals(room, loaded.read(0).object());
    }
}
