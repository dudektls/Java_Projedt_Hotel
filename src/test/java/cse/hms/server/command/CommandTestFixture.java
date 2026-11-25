package cse.hms.server.command;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.log.LogAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import cse.hms.server.resource.reservation.PaymentStatus;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class CommandTestFixture {
    public final ResourceAPI resources;
    public final CommandAPI commands;
    public final String managerToken;
    public final String staffToken;
    public final Path logFile;

    public CommandTestFixture(Path directory) throws IOException {
        resources = new ResourceAPI(directory.resolve("data"),
                directory.resolve("keys"), directory.resolve("missing.env"));
        assertEquals(ResultCode.SUCCESS, resources.getEmployeeapi().create(
                new EmployeeCreateRecord("manager-secret", "manager", "Kim", "Manager", true)));
        assertEquals(ResultCode.SUCCESS, resources.getEmployeeapi().create(
                new EmployeeCreateRecord("staff-secret", "staff", "Lee", "Staff", false)));
        logFile = directory.resolve("commands.log");
        commands = new CommandAPI(resources, new LogAPI(logFile));
        managerToken = success(commands.login("manager", "manager-secret"));
        staffToken = success(commands.login("staff", "staff-secret"));
    }

    public static RoomCreateRecord room(int number) {
        return new RoomCreateRecord(number, new BigDecimal("100"),
                new BigDecimal("100"), null, false);
    }

    public static ReservationCreateRecord reservation(int customerId, int roomId) {
        LocalDateTime checkIn = LocalDateTime.of(2026, 11, 23, 14, 0);
        return new ReservationCreateRecord(customerId, 1, roomId, 1, null,
                new BigDecimal("100"), ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                checkIn, checkIn.plusDays(1), checkIn, checkIn.plusDays(1));
    }

    public static <T> T success(ResultRecord<T> result) {
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}
