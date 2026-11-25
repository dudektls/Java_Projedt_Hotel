package cse.hms.server.command.room;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RoomCommandTest {
    @TempDir Path directory;

    @Test
    void managerChangesRoomsWhileStaffCanOnlyReadThem() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.staffToken,
                new CreateRoomCommand(CommandTestFixture.room(101))).code());
        assertEquals(0, fixture.resources.getRoomapi().getNextId());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new CreateRoomCommand(CommandTestFixture.room(101))).code());
        assertEquals(101, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadRoomCommand(0))).roomNumber());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new AvailableRoomsCommand())).size());
        assertEquals(0, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchRoomNumberCommand(101))).id());

        RoomCreateRecord changed = new RoomCreateRecord(101,
                new BigDecimal("100"), new BigDecimal("120"), "성수기", false);
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new UpdateRoomCommand(0, changed)).code());
        assertEquals(new BigDecimal("120"), CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadRoomCommand(0))).rate());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new DeleteRoomCommand(0)).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new ReadRoomCommand(0)).code());
    }
}
