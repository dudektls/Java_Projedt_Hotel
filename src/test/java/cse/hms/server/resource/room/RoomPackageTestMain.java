/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.room;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class RoomPackageTest {

    @Test
    void roomIdsRemainStableAfterDeleteAndUpdate(){
        RoomAPI api = new RoomAPI(5);
        RoomCreateRecord first = new RoomCreateRecord(101, BigDecimal.TEN,
                BigDecimal.TEN, null, false);
        assertEquals(ResultCode.SUCCESS, api.create(first));
        assertEquals(ResultCode.SUCCESS, api.create(new RoomCreateRecord(102,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(ResultCode.DUPLICATE, api.create(first));
        assertEquals(ResultCode.SUCCESS, api.delete(5));
        assertEquals(ResultCode.SUCCESS, api.create(new RoomCreateRecord(103,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(7, success(api.searchRoomNumber(103)).id());
        assertEquals(ResultCode.SUCCESS, api.update(6, new RoomCreateRecord(104,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(ResultCode.NOT_FOUND, api.searchRoomNumber(102).code());
        assertEquals(6, success(api.searchRoomNumber(104)).id());
        assertEquals(ResultCode.SUCCESS, api.load(new RoomRead(105, BigDecimal.TEN,
                BigDecimal.TEN, null, false, 12)));
        assertEquals(13, api.getNextId());
        assertEquals(3, success(api.saves()).size());
    }

    @Test
    void roomsValidateRatesAndOnlyReturnAvailableRooms(){
        RoomAPI api = new RoomAPI();
        assertEquals(ResultCode.INVALID_REQUEST, api.create(null));
        assertEquals(ResultCode.INVALID_RANGE, api.create(new RoomCreateRecord(0,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(ResultCode.INVALID_REQUEST, api.create(new RoomCreateRecord(101,
                BigDecimal.TEN, new BigDecimal("12"), null, false)));
        assertEquals(0, api.getNextId());
        assertEquals(ResultCode.SUCCESS, api.create(new RoomCreateRecord(101,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(ResultCode.SUCCESS, api.create(new RoomCreateRecord(102,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(ResultCode.SUCCESS, api.setOccupied(0, true));
        assertEquals(List.of(1), success(api.availableRooms()).stream()
                .map(RoomRead::id).toList());
        assertEquals(ResultCode.DUPLICATE, api.update(1, new RoomCreateRecord(101,
                BigDecimal.TEN, BigDecimal.TEN, null, false)));
        assertEquals(102, success(api.read(1)).roomNumber());
        assertEquals(ResultCode.NOT_FOUND, api.setOccupied(99, true));
    }

    private static <T> T success(ResultRecord<T> result){
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}
