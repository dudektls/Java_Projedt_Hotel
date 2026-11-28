package cse.hms.server.command.reservation;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.customer.CustomerCreateRecord;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationStatus;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReservationCommandTest {
    @TempDir Path directory;

    @Test
    void staffReservationRunsThroughCheckInCheckoutAndBilling() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.SUCCESS, fixture.resources.getCustomerapi().create(
                new CustomerCreateRecord("Lee", "010-1111", "Busan", "Guest")));
        assertEquals(ResultCode.SUCCESS, fixture.resources.getRoomapi().create(
                CommandTestFixture.room(101)));

        ReservationCreateRecord original = CommandTestFixture.reservation(0, 0);
        int createdId = CommandTestFixture.success(fixture.commands.execute(fixture.staffToken,
                new CreateReservationCommand(original))).reservationId();
        assertEquals(0, createdId);
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchReservationsByRoomIdCommand(0))).size());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new SearchFoodOrdersByReservationIdCommand(0)).code());

        ReservationCreateRecord changed = new ReservationCreateRecord(
                original.customerId(), original.employeeId(), original.roomId(),
                original.guestsNumber(), original.creditNumber(), new BigDecimal("120"),
                original.reservationStatus(), original.paymentStatus(), original.checkIn(),
                original.checkOut(), original.expectedCheckIn(), original.expectedCheckOut());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new UpdateReservationCommand(0, changed)).code());
        assertEquals(new BigDecimal("120"), CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadReservationCommand(0))).price());
        assertEquals(ResultCode.SUCCESS,
                fixture.commands.execute(fixture.staffToken, new CheckInCommand(createdId)).code());
        assertEquals(ResultCode.SUCCESS,
                fixture.commands.execute(fixture.staffToken, new CheckOutCommand(0)).code());
        assertEquals(ReservationStatus.CHECKED_OUT,
                fixture.resources.getReservationapi().read(0).object().reservationStatus());
        assertFalse(fixture.resources.getRoomapi().read(0).object().occupied());
        assertEquals(1, fixture.resources.getBillsapi().getNextId());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new DeleteReservationCommand(99)).code());
    }

    @Test
    void reservationWithMissingRoomIsRejectedBeforeCheckIn() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.SUCCESS, fixture.resources.getCustomerapi().create(
                new CustomerCreateRecord("Lee", "010-2222", "Busan", "Guest")));
        ReservationCreateRecord invalid = CommandTestFixture.reservation(0, 101);

        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new CreateReservationCommand(invalid)).code());
        assertEquals(0, fixture.resources.getReservationapi().getNextId());
    }
}
