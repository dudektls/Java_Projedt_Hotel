package cse.hms.server.command;

import cse.hms.server.ResultCode;
import cse.hms.server.command.room.ReadRoomCommand;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CommandCoreTest {
    @TempDir Path directory;

    @Test
    void rejectsMissingCommandAndUnauthenticatedExecution() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.INVALID_REQUEST,
                fixture.commands.execute(fixture.staffToken, null).code());
        assertEquals(ResultCode.UNAUTHENTICATED,
                fixture.commands.execute(null, new ReadRoomCommand(0)).code());
        String log = Files.readString(fixture.logFile);
        assertTrue(log.contains("ReadRoomCommand"));
        assertTrue(log.contains("UNAUTHENTICATED"));
    }
}
