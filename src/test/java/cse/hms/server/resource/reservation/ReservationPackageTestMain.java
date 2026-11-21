/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.reservation;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 11.
 */

class ReservationPackageTest {
    private static final LocalDateTime CREATED = LocalDateTime.of(2020, 1, 1, 9, 0);
    private static final LocalDateTime IN = LocalDateTime.of(2030, 1, 10, 15, 0);
    private static final LocalDateTime OUT = LocalDateTime.of(2030, 1, 12, 11, 0);
    private static final BigDecimal PRICE = new BigDecimal("100000");

    @Test
    void createAndRead() {
        ReservationAPI api = new ReservationAPI(40);
        assertEquals(ResultCode.SUCCESS, api.create(create(1, 2, 101, IN, OUT)));

        ReservationRead actual = success(api.read(40));
        assertEquals(40, actual.reservationId());
        assertEquals(101, actual.roomId());
        assertEquals("4111111111111111", actual.creditNumber());
        assertEquals(IN, actual.expectedCheckIn());
        assertEquals(OUT, actual.expectedCheckOut());
        assertTrue(actual.createdAt() != null);
        assertEquals(actual.createdAt(), actual.modifiedAt());
    }

    @Test
    void overlappingActiveReservationsConflictButAdjacentOrOtherRoomsDoNot() {
        ReservationAPI api = new ReservationAPI(7);
        assertEquals(ResultCode.SUCCESS, api.create(create(1, 2, 101, IN, OUT)));
        assertEquals(ResultCode.CONFLICT,
                api.create(create(3, 4, 101, IN.plusHours(1), OUT.plusHours(1))));
        assertEquals(ResultCode.NOT_FOUND, api.read(8).code());

        assertEquals(ResultCode.SUCCESS, api.create(create(3, 4, 202, IN, OUT)));
        assertEquals(ResultCode.SUCCESS, api.create(create(5, 6, 101, OUT, OUT.plusDays(1))));
        assertEquals(3, success(api.saves()).size());
    }

    @Test
    void canceledReservationDoesNotBlockSameRoom() {
        ReservationAPI api = new ReservationAPI();
        ReservationRead canceled = saved(7, 1, 2, 101, ReservationStatus.CANCELED, IN, OUT);
        assertEquals(ResultCode.SUCCESS, api.load(canceled));
        assertEquals(ResultCode.SUCCESS, api.create(create(3, 4, 101, IN, OUT)));
        assertEquals(8, success(api.read(8)).reservationId());
    }

    @Test
    void updateRejectsConflictAndPreservesCreationTime() {
        ReservationAPI api = new ReservationAPI();
        assertEquals(ResultCode.SUCCESS,
                api.load(saved(7, 1, 2, 101, ReservationStatus.RESERVED, IN, OUT)));
        assertEquals(ResultCode.SUCCESS,
                api.load(saved(8, 3, 4, 202, ReservationStatus.RESERVED, IN, OUT)));

        assertEquals(ResultCode.CONFLICT, api.update(8, create(3, 4, 101, IN, OUT)));
        assertEquals(202, success(api.read(8)).roomId());

        ReservationCreateRecord changed = new ReservationCreateRecord(
                5, 6, 303, 3, "5555555555554444", new BigDecimal("150000"),
                ReservationStatus.CHECKED_IN, PaymentStatus.PAID,
                IN, OUT, IN, OUT);
        assertEquals(ResultCode.SUCCESS, api.update(7, changed));
        ReservationRead updated = success(api.read(7));
        assertEquals(CREATED, updated.createdAt());
        assertEquals(303, updated.roomId());
        assertEquals(ReservationStatus.CHECKED_IN, updated.reservationStatus());
        assertEquals(PaymentStatus.PAID, updated.paymentStatus());
        assertTrue(updated.modifiedAt().isAfter(CREATED));
        assertTrue(success(api.saves()).contains(updated));
    }

    @Test
    void loadSaveDeleteAndNextId() {
        ReservationAPI api = new ReservationAPI();
        ReservationRead stored = saved(7, 1, 2, 101, ReservationStatus.RESERVED, IN, OUT);
        assertEquals(ReservationRead.class, api.type());
        assertTrue(success(api.saves()).isEmpty());

        assertEquals(ResultCode.SUCCESS, api.load(stored));
        assertEquals(stored, success(api.read(7)));
        assertEquals(List.of(stored), success(api.saves()));
        assertEquals(ResultCode.DUPLICATE, api.load(stored));
        assertEquals(ResultCode.SUCCESS, api.create(create(3, 4, 202, IN, OUT)));
        assertEquals(8, success(api.read(8)).reservationId());

        assertEquals(ResultCode.SUCCESS, api.delete(7));
        assertEquals(ResultCode.NOT_FOUND, api.read(7).code());
        assertEquals(ResultCode.NOT_FOUND, api.delete(7));
        assertEquals(List.of(success(api.read(8))), success(api.saves()));
    }

    @Test
    void searchesFindCreatedReservation() {
        ReservationAPI api = new ReservationAPI();
        assertEquals(ResultCode.SUCCESS, api.create(create(1, 2, 101, IN, OUT)));
        ReservationRead expected = success(api.read(0));

        assertEquals(List.of(expected), success(api.searchByRoomId(101)));
        assertEquals(List.of(expected), success(api.searchByCustomerId(1)));
        assertEquals(List.of(expected), success(api.searchByEmployeeId(2)));
        assertEquals(List.of(expected), success(api.searchByCheckIn(IN)));
        assertEquals(List.of(expected), success(api.searchByCheckOut(OUT)));
    }

    @Test
    void loadedReservationCanBeSearchedByTime() {
        ReservationAPI api = new ReservationAPI();
        ReservationRead stored = saved(7, 1, 2, 101, ReservationStatus.RESERVED, IN, OUT);

        assertEquals(ResultCode.SUCCESS, api.load(stored));
        assertEquals(List.of(stored), success(api.searchByCheckIn(IN)));
        assertEquals(List.of(stored), success(api.searchByCheckOut(OUT)));
    }

    @Test
    void updateReplacesOldSearchIndexes() {
        ReservationAPI api = new ReservationAPI();
        assertEquals(ResultCode.SUCCESS, api.create(create(1, 2, 101, IN, OUT)));
        LocalDateTime newIn = IN.plusDays(3);
        LocalDateTime newOut = OUT.plusDays(3);

        assertEquals(ResultCode.SUCCESS, api.update(0, create(3, 4, 202, newIn, newOut)));
        ReservationRead updated = success(api.read(0));
        assertEquals(ResultCode.NOT_FOUND, api.searchByRoomId(101).code());
        assertEquals(ResultCode.NOT_FOUND, api.searchByCustomerId(1).code());
        assertEquals(ResultCode.NOT_FOUND, api.searchByEmployeeId(2).code());
        assertEquals(ResultCode.NOT_FOUND, api.searchByCheckIn(IN).code());
        assertEquals(ResultCode.NOT_FOUND, api.searchByCheckOut(OUT).code());
        assertEquals(List.of(updated), success(api.searchByRoomId(202)));
        assertEquals(List.of(updated), success(api.searchByCustomerId(3)));
        assertEquals(List.of(updated), success(api.searchByEmployeeId(4)));
        assertEquals(List.of(updated), success(api.searchByCheckIn(newIn)));
        assertEquals(List.of(updated), success(api.searchByCheckOut(newOut)));
    }

    @Test
    void invalidInputsAndMissingIdsReturnCodes() {
        ReservationAPI api = new ReservationAPI();
        assertEquals(ResultCode.INVALID_REQUEST, api.create(null));
        assertEquals(ResultCode.INVALID_REQUEST, api.update(99, null));
        assertEquals(ResultCode.INVALID_REQUEST, api.load(null));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(new ReservationCreateRecord(1, 2, 101, 2, null, null,
                        ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                        IN, OUT, IN, OUT)));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(new ReservationCreateRecord(1, 2, 101, 2, null, PRICE,
                        null, PaymentStatus.UNPAID, IN, OUT, IN, OUT)));
        assertEquals(ResultCode.NOT_FOUND, api.update(99, create(1, 2, 101, IN, OUT)));
        assertEquals(ResultCode.NOT_FOUND, api.delete(99));
        assertEquals(ResultCode.NOT_FOUND, api.read(99).code());
        assertEquals(ResultCode.INVALID_REQUEST, api.searchByCheckIn(null).code());
        assertEquals(ResultCode.INVALID_REQUEST, api.searchByCheckOut(null).code());
    }

    @Test
    void invalidPriceGuestCountAndDatesAreRejected() {
        ReservationAPI api = new ReservationAPI();
        assertEquals(ResultCode.INVALID_RANGE,
                api.create(new ReservationCreateRecord(1, 2, 101, 2, null,
                        new BigDecimal("-1"), ReservationStatus.RESERVED,
                        PaymentStatus.UNPAID, IN, OUT, IN, OUT)));
        assertEquals(ResultCode.INVALID_RANGE,
                api.create(new ReservationCreateRecord(1, 2, 101, 0, null,
                        PRICE, ReservationStatus.RESERVED,
                        PaymentStatus.UNPAID, IN, OUT, IN, OUT)));
        assertEquals(ResultCode.INVALID_RANGE, api.create(create(1, 2, 101, OUT, IN)));
        assertTrue(success(api.saves()).isEmpty());
    }

    private static ReservationCreateRecord create(
            int customerId, int employeeId, int roomId,
            LocalDateTime in, LocalDateTime out) {
        return new ReservationCreateRecord(customerId, employeeId, roomId, 2,
                "4111111111111111", PRICE, ReservationStatus.RESERVED,
                PaymentStatus.UNPAID, in, out, in, out);
    }

    private static ReservationRead saved(
            int id, int customerId, int employeeId, int roomId,
            ReservationStatus status, LocalDateTime in, LocalDateTime out) {
        return new ReservationRead(id, customerId, employeeId, roomId, 2,
                "4111111111111111", PRICE, status, PaymentStatus.UNPAID,
                CREATED, CREATED, in, out, in, out);
    }

    private static <T> T success(ResultRecord<T> result) {
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}
