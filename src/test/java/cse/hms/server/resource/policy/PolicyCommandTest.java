package cse.hms.server.command.policy;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.policy.PolicyRead;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PolicyCommandTest {
    @TempDir Path directory;

    @Test
    void onlyManagerCanReadAndChangeHotelPolicy() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        PolicyRead current = CommandTestFixture.success(fixture.commands.execute(
                fixture.managerToken, new ReadPolicyCommand()));
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.staffToken,
                new ReadPolicyCommand()).code());

        PolicyRead changed = new PolicyRead(LocalTime.of(19, 0),
                current.lateCheckOutTime(), current.guaranteedPaymentTime(),
                current.lateCheckOutExtraNights(), current.modifiedAt());
        assertEquals(ResultCode.FORBIDDEN, fixture.commands.execute(fixture.staffToken,
                new UpdatePolicyCommand(changed)).code());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.managerToken,
                new UpdatePolicyCommand(changed)).code());
        assertEquals(LocalTime.of(19, 0), CommandTestFixture.success(fixture.commands.execute(
                fixture.managerToken, new ReadPolicyCommand())).autoCancelTime());
        assertEquals(ResultCode.INVALID_REQUEST, fixture.commands.execute(fixture.managerToken,
                new UpdatePolicyCommand(null)).code());
    }
}
