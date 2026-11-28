package cse.hms.server.scheduler;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.log.LogAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillRead;
import cse.hms.server.resource.bills.BillType;
import cse.hms.server.resource.reservation.PaymentStatus;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationRead;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SchedulerAPITest {

    @TempDir Path directory;

    @Test
    void autoCancelCancelsUnguaranteedReservationsPastExpectedCheckIn() throws IOException {
        // 준비
        ResourceAPI resources = resources();
        createRoom(resources, 101);
        createRoom(resources, 102);
        createRoom(resources, 103);
        int guaranteedId = createReservation(resources, 0, "1234-5678",
                LocalDateTime.now().minusHours(1));
        int unguaranteedId = createReservation(resources, 1, null,
                LocalDateTime.now().minusHours(1));
        int futureId = createReservation(resources, 2, null,
                LocalDateTime.now().plusDays(1));
        Path logFile = directory.resolve("commands.log");
        SchedulerAPI scheduler = new SchedulerAPI(resources, new LogAPI(logFile));

        // 실행
        assertEquals(ResultCode.SUCCESS, scheduler.runAutoCancel());

        // 검증
        assertEquals(ReservationStatus.CANCELED,
                read(resources, unguaranteedId).reservationStatus());
        assertEquals(ReservationStatus.RESERVED,
                read(resources, guaranteedId).reservationStatus());
        assertEquals(ReservationStatus.RESERVED,
                read(resources, futureId).reservationStatus());
        assertTrue(Files.readString(logFile).contains("AutoCancel"));
    }

    @Test
    void guaranteedMustPayCancelsAndCreatesCheckoutBillAtUnpaid() throws IOException {
        // 준비
        ResourceAPI resources = resources();
        createRoom(resources, 101);
        int reservationId = createReservation(resources, 0, "VISA-1234",
                LocalDateTime.now().minusHours(1));
        SchedulerAPI scheduler = new SchedulerAPI(resources, new LogAPI(directory.resolve("c.log")));

        // 실행
        assertEquals(ResultCode.SUCCESS, scheduler.runGuaranteedMustPay());

        // 검증
        ReservationRead after = read(resources, reservationId);
        assertEquals(ReservationStatus.CANCELED, after.reservationStatus());
        assertEquals(PaymentStatus.UNPAID, after.paymentStatus());
        ResultRecord<List<BillRead>> bills =
                resources.getBillsapi().searchByReservationId(reservationId);
        assertEquals(ResultCode.SUCCESS, bills.code());
        assertEquals(1, bills.object().size());
        assertEquals(BillType.CHECKOUT, bills.object().get(0).billType());
        assertEquals(BigDecimal.ZERO, bills.object().get(0).paidAmount());
    }

    @Test
    void lateCheckoutAddsExtraNightChargeOnCheckedInOverstay() throws IOException {
        // 준비
        ResourceAPI resources = resources();
        createRoom(resources, 101);
        LocalDateTime past = LocalDateTime.now().minusDays(1);
        int reservationId = createCheckedInReservation(resources, past.minusDays(1), past);
        BigDecimal priceBefore = read(resources, reservationId).price();
        SchedulerAPI scheduler = new SchedulerAPI(resources, new LogAPI(directory.resolve("c.log")));

        // 실행
        assertEquals(ResultCode.SUCCESS, scheduler.runLateCheckout());

        // 검증: 가격이 증가하고 체크아웃 예정일이 뒤로 밀린다
        ReservationRead after = read(resources, reservationId);
        assertTrue(after.price().compareTo(priceBefore) > 0,
                "late checkout 요금이 누적되어야 한다");
        assertTrue(after.expectedCheckOut().isAfter(past),
                "expectedCheckOut은 연장되어야 한다");
    }

    @Test
    void autoCancelHandlesEmptyReservationListGracefully() throws IOException {
        // 준비
        ResourceAPI resources = resources();
        SchedulerAPI scheduler = new SchedulerAPI(resources, new LogAPI(directory.resolve("c.log")));

        // 실행, 검증
        assertEquals(ResultCode.SUCCESS, scheduler.runAutoCancel());
        assertEquals(ResultCode.SUCCESS, scheduler.runGuaranteedMustPay());
        assertEquals(ResultCode.SUCCESS, scheduler.runLateCheckout());
    }

    @Test
    void stopIsIdempotentAndStartRefusesDoubleStart() throws IOException {
        // 준비
        ResourceAPI resources = resources();
        SchedulerAPI scheduler = new SchedulerAPI(resources, new LogAPI(directory.resolve("c.log")));

        // 실행, 검증
        assertEquals(ResultCode.SUCCESS, scheduler.start());
        assertEquals(ResultCode.CONFLICT, scheduler.start());
        assertEquals(ResultCode.SUCCESS, scheduler.stop());
        assertEquals(ResultCode.SUCCESS, scheduler.stop());
    }

    private ResourceAPI resources() throws IOException {
        return new ResourceAPI(directory.resolve("data"),
                directory.resolve("keys"), directory.resolve("missing.env"));
    }

    private void createRoom(ResourceAPI resources, int number) {
        assertEquals(ResultCode.SUCCESS, resources.getRoomapi().create(
                new RoomCreateRecord(number, new BigDecimal("100"),
                        new BigDecimal("100"), null, false)));
    }

    private int createReservation(ResourceAPI resources, int roomId, String creditNumber,
            LocalDateTime expectedCheckIn) {
        int id = resources.getReservationapi().getNextId();
        LocalDateTime out = expectedCheckIn.plusDays(1);
        assertEquals(ResultCode.SUCCESS, resources.getReservationapi().create(
                new ReservationCreateRecord(0, 0, roomId, 1, creditNumber,
                        new BigDecimal("100"), ReservationStatus.RESERVED,
                        PaymentStatus.UNPAID, expectedCheckIn, out,
                        expectedCheckIn, out)));
        return id;
    }

    private int createCheckedInReservation(ResourceAPI resources,
            LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut) {
        int id = resources.getReservationapi().getNextId();
        assertEquals(ResultCode.SUCCESS, resources.getReservationapi().create(
                new ReservationCreateRecord(0, 0, 0, 1, null,
                        new BigDecimal("100"), ReservationStatus.CHECKED_IN,
                        PaymentStatus.UNPAID, expectedCheckIn, expectedCheckOut,
                        expectedCheckIn, expectedCheckOut)));
        return id;
    }

    private ReservationRead read(ResourceAPI resources, int id) {
        ResultRecord<ReservationRead> r = resources.getReservationapi().read(id);
        assertFalse(r.object() == null);
        return r.object();
    }
}
