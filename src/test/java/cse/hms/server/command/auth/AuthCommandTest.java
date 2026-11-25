package cse.hms.server.command.auth;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.command.room.ReadRoomCommand;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuthCommandTest {
    @TempDir Path directory;

    @Test
    void loginRejectsWrongPasswordAndLogoutRevokesSessionWithoutLoggingSecrets()
            throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        assertEquals(ResultCode.AUTHENTICATION_FAILED,
                fixture.commands.login("staff", "wrong").code());
        assertEquals(ResultCode.SUCCESS,
                fixture.commands.execute(fixture.staffToken, new LogoutCommand()).code());
        assertEquals(ResultCode.UNAUTHENTICATED,
                fixture.commands.execute(fixture.staffToken, new ReadRoomCommand(0)).code());

        String log = Files.readString(fixture.logFile);
        assertTrue(log.contains("LoginCommand"));
        assertTrue(log.contains("LogoutCommand"));
        assertFalse(log.contains("staff-secret"));
        assertFalse(log.contains("manager-secret"));
    }
}
