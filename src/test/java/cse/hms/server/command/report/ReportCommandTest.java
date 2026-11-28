package cse.hms.server.command.report;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.bills.BillCreateRecord;
import cse.hms.server.resource.bills.BillLine;
import cse.hms.server.resource.bills.BillType;
import cse.hms.server.resource.bills.PaymentType;
import cse.hms.server.resource.food.FoodCreateRecord;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.food.OrderItem;
import cse.hms.server.resource.food.OrderStatus;
import cse.hms.server.resource.food.ServiceType;
import cse.hms.server.resource.reservation.PaymentStatus;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportCommandTest {
    @TempDir Path directory;

    @Test
    void occupancyReportCountsCheckedInStaysAndRequiresManager() throws IOException {
        // 준비
        CommandTestFixture fixture = seed();
        ReportRange range = new ReportRange(LocalDate.of(2026, 11, 20),
                LocalDate.of(2026, 11, 22));

        // 실행
        ResultRecord<OccupancyReport> staffResult = fixture.commands.execute(
                fixture.staffToken, new OccupancyReportCommand(range));
        ResultRecord<OccupancyReport> managerResult = fixture.commands.execute(
                fixture.managerToken, new OccupancyReportCommand(range));

        // 검증
        assertEquals(ResultCode.FORBIDDEN, staffResult.code());
        assertEquals(ResultCode.SUCCESS, managerResult.code());
        OccupancyReport report = managerResult.object();
        assertEquals(2, report.totalRooms());
        assertEquals(3, report.days().size());
        assertEquals(LocalDate.of(2026, 11, 20), report.days().get(0).date());
        assertEquals(LocalDate.of(2026, 11, 21), report.days().get(1).date());
        assertEquals(1, report.days().get(1).occupiedRooms(),
                "체크인한 하루 동안 1실이 점유 중이어야 한다");
        assertTrue(report.averageRate() > 0.0);
    }

    @Test
    void forecastReportCountsReservedStays() throws IOException {
        // 준비
        CommandTestFixture fixture = seed();
        ReportRange range = new ReportRange(LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3));

        // 실행
        ResultRecord<ForecastReport> result = fixture.commands.execute(
                fixture.managerToken, new ForecastReportCommand(range));

        // 검증
        assertEquals(ResultCode.SUCCESS, result.code());
        assertEquals(2, result.object().totalRooms());
        assertEquals(1, result.object().days().get(0).reservedRooms());
    }

    @Test
    void exceptionReportListsChangedRatesAndMenuPrices() throws IOException {
        // 준비
        CommandTestFixture fixture = seed();

        // 실행
        ResultRecord<ExceptionReport> result = fixture.commands.execute(
                fixture.managerToken, new ExceptionReportCommand(
                        new ReportRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31))));

        // 검증
        assertEquals(ResultCode.SUCCESS, result.code());
        assertEquals(2, result.object().items().size());
        assertTrue(result.object().items().stream()
                .anyMatch(item -> "ROOM_RATE".equals(item.type()) && "102".equals(item.target())));
        assertTrue(result.object().items().stream()
                .anyMatch(item -> "MENU_PRICE".equals(item.type()) && "Soup".equals(item.target())));
    }

    @Test
    void revenueRoomReportSumsCheckoutBillsByDay() throws IOException {
        // 준비
        CommandTestFixture fixture = seed();
        createCheckoutBill(fixture, new BigDecimal("150"));
        LocalDate today = LocalDate.now();

        // 실행
        ResultRecord<RoomRevenueReport> result = fixture.commands.execute(
                fixture.managerToken, new RoomRevenueReportCommand(
                        new ReportRange(today.minusDays(1), today.plusDays(1))));

        // 검증
        assertEquals(ResultCode.SUCCESS, result.code());
        assertEquals(0, result.object().totalRevenue().compareTo(new BigDecimal("150")),
                "CHECKOUT 영수증만 집계된다");
    }

    @Test
    void revenueFoodReportGroupsByServiceChannel() throws IOException {
        // 준비
        CommandTestFixture fixture = seed();
        BigDecimal foodPrice = new BigDecimal("12");
        int orderId = createServedOrder(fixture, ServiceType.ROOM_SERVICE, foodPrice);
        createMealBillLinkedTo(fixture, orderId, foodPrice);
        LocalDate today = LocalDate.now();

        // 실행
        ResultRecord<FoodRevenueReport> result = fixture.commands.execute(
                fixture.managerToken, new FoodRevenueReportCommand(
                        new ReportRange(today.minusDays(1), today.plusDays(1))));

        // 검증
        assertEquals(ResultCode.SUCCESS, result.code());
        assertEquals(0, result.object().totalRevenue().compareTo(foodPrice));
        assertEquals(0, result.object().byChannel().get("ROOM_SERVICE").compareTo(foodPrice));
        assertEquals(0, result.object().byChannel().get("RESTAURANT").compareTo(BigDecimal.ZERO));
    }

    @Test
    void reportRejectsInvalidRange() throws IOException {
        // 준비
        CommandTestFixture fixture = seed();

        // 실행, 검증
        ResultRecord<OccupancyReport> empty = fixture.commands.execute(
                fixture.managerToken, new OccupancyReportCommand(null));
        assertEquals(ResultCode.INVALID_REQUEST, empty.code());

        ResultRecord<OccupancyReport> reversed = fixture.commands.execute(
                fixture.managerToken, new OccupancyReportCommand(
                        new ReportRange(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1))));
        assertEquals(ResultCode.INVALID_RANGE, reversed.code());
    }

    private CommandTestFixture seed() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.SUCCESS, fixture.resources.getRoomapi().create(
                new RoomCreateRecord(101, new BigDecimal("100"),
                        new BigDecimal("100"), null, false)));
        assertEquals(ResultCode.SUCCESS, fixture.resources.getRoomapi().create(
                new RoomCreateRecord(102, new BigDecimal("100"),
                        new BigDecimal("150"), "성수기", false)));
        assertEquals(ResultCode.SUCCESS, fixture.resources.getFoodapi().create(
                new FoodCreateRecord("Soup", "Lunch", new BigDecimal("10"),
                        new BigDecimal("12"), "원가 상승", true)));
        LocalDateTime past = LocalDateTime.of(2026, 11, 21, 12, 0);
        assertEquals(ResultCode.SUCCESS, fixture.resources.getReservationapi().create(
                new ReservationCreateRecord(0, 0, 0, 1, null,
                        new BigDecimal("100"), ReservationStatus.CHECKED_IN,
                        PaymentStatus.UNPAID, past, past.plusDays(1), past, past.plusDays(1))));
        LocalDateTime future = LocalDateTime.of(2026, 12, 1, 12, 0);
        assertEquals(ResultCode.SUCCESS, fixture.resources.getReservationapi().create(
                new ReservationCreateRecord(0, 0, 0, 1, null,
                        new BigDecimal("100"), ReservationStatus.RESERVED,
                        PaymentStatus.UNPAID, future, future.plusDays(1), future, future.plusDays(1))));
        return fixture;
    }

    private void createCheckoutBill(CommandTestFixture fixture, BigDecimal paid) {
        assertEquals(ResultCode.SUCCESS, fixture.resources.getBillsapi().create(
                new BillCreateRecord(BillType.CHECKOUT, 0, 0, 0,
                        java.util.List.of(),
                        java.util.List.of(new BillLine("Room", paid, 1)),
                        PaymentType.CASH, paid)));
    }

    private int createServedOrder(CommandTestFixture fixture, ServiceType channel,
            BigDecimal paid) {
        int orderId = fixture.resources.getFoodapi().getNextOrderId();
        Integer reservationId = channel == ServiceType.ROOM_SERVICE ? 0 : null;
        Integer roomId = channel == ServiceType.ROOM_SERVICE ? 0 : null;
        assertEquals(ResultCode.SUCCESS, fixture.resources.getFoodapi().createOrder(
                new OrderCreateRecord(java.util.List.of(new OrderItem(0, 1)),
                        channel, reservationId, roomId, LocalDateTime.now(), OrderStatus.SERVED,
                        cse.hms.server.resource.food.PaymentType.CASH, paid)));
        return orderId;
    }

    private void createMealBillLinkedTo(CommandTestFixture fixture, int orderId,
            BigDecimal paid) {
        assertEquals(ResultCode.SUCCESS, fixture.resources.getBillsapi().create(
                new BillCreateRecord(BillType.MEAL, 0, 0, 0,
                        java.util.List.of(orderId),
                        java.util.List.of(new BillLine("Meal", paid, 1)),
                        PaymentType.CASH, paid)));
    }
}
