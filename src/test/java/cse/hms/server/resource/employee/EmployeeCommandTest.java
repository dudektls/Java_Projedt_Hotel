package cse.hms.server.command.employee;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EmployeeCommandTest {
    @TempDir Path directory;

    @Test
    void onlyCurrentManagersCanManageEmployees() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        EmployeeCreateRecord employee = new EmployeeCreateRecord(
                "new-secret", "new-user", "Park", "New", false);
        assertEquals(ResultCode.FORBIDDEN,
                fixture.commands.execute(fixture.staffToken,
                        new CreateEmployeeCommand(employee)).code());
        assertEquals(2, fixture.resources.getEmployeeapi().getNextId());

        assertEquals(ResultCode.SUCCESS,
                fixture.commands.execute(fixture.managerToken,
                        new CreateEmployeeCommand(employee)).code());
        assertEquals("new-user", CommandTestFixture.success(fixture.commands.execute(
                fixture.managerToken, new ReadEmployeeCommand(2))).loginId());
        assertEquals(ResultCode.SUCCESS,
                fixture.commands.execute(fixture.managerToken, new DeleteEmployeeCommand(2)).code());
        assertEquals(ResultCode.NOT_FOUND,
                fixture.commands.execute(fixture.managerToken, new ReadEmployeeCommand(2)).code());

        assertEquals(ResultCode.SUCCESS,
                fixture.commands.execute(fixture.managerToken, new UpdateEmployeeCommand(0,
                        new EmployeeCreateRecord("manager-secret", "manager",
                                "Kim", "Manager", false))).code());
        assertEquals(ResultCode.FORBIDDEN,
                fixture.commands.execute(fixture.managerToken,
                        new CreateEmployeeCommand(employee)).code());
    }
}
