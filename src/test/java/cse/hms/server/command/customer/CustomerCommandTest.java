package cse.hms.server.command.customer;

import cse.hms.server.ResultCode;
import cse.hms.server.command.CommandTestFixture;
import cse.hms.server.resource.customer.CustomerCreateRecord;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CustomerCommandTest {
    @TempDir Path directory;

    @Test
    void staffCanMaintainCustomerAndSearchIndexes() throws IOException {
        CommandTestFixture fixture = new CommandTestFixture(directory);
        CustomerCreateRecord original = new CustomerCreateRecord(
                "Kim", "010-1111", "Busan", "Mina");
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new CreateCustomerCommand(original)).code());
        assertEquals("Mina", CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new ReadCustomerCommand(0))).name());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchCustomerLastNameCommand("Kim"))).size());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchCustomerNameCommand("Mina"))).size());
        assertEquals(ResultCode.INVALID_REQUEST, fixture.commands.execute(fixture.staffToken,
                new SearchCustomerLastNameCommand(null)).code());

        CustomerCreateRecord changed = new CustomerCreateRecord(
                "Lee", "010-2222", "Seoul", "Jina");
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new UpdateCustomerCommand(0, changed)).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new SearchCustomerPhoneNumberCommand("010-1111")).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new SearchCustomerLastNameCommand("Kim")).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new SearchCustomerNameCommand("Mina")).code());
        assertEquals(1, CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchCustomerNameCommand("Jina"))).size());
        assertEquals("Lee", CommandTestFixture.success(fixture.commands.execute(
                fixture.staffToken, new SearchCustomerPhoneNumberCommand("010-2222"))).lastName());
        assertEquals(ResultCode.SUCCESS, fixture.commands.execute(fixture.staffToken,
                new DeleteCustomerCommand(0)).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new ReadCustomerCommand(0)).code());
        assertEquals(ResultCode.NOT_FOUND, fixture.commands.execute(fixture.staffToken,
                new SearchCustomerNameCommand("Jina")).code());
    }
}
