package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.customer.CustomerCreateRecord;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SearchIndexPersistenceTest {
    @TempDir Path directory;

    @Test
    void nameAndLastNameIndexesAreRebuiltAfterReload() throws Exception {
        Path data = directory.resolve("data");
        Path keys = directory.resolve("keys");
        Path env = directory.resolve("missing.env");
        ResourceAPI first = new ResourceAPI(data, keys, env);
        assertEquals(ResultCode.SUCCESS, first.getCustomerapi().create(
                new CustomerCreateRecord("Park", "010-1234", "Busan", "Min")));
        assertEquals(ResultCode.SUCCESS, first.getEmployeeapi().create(
                new EmployeeCreateRecord("secret", "staff", "Kim", "Jin", false)));
        assertEquals(ResultCode.SUCCESS, first.save());

        ResourceAPI reloaded = new ResourceAPI(data, keys, env);
        assertEquals(1, reloaded.getCustomerapi().searchLastName("Park").object().size());
        assertEquals(1, reloaded.getCustomerapi().searchName("Min").object().size());
        assertEquals(1, reloaded.getEmployeeapi().searchLastName("Kim").object().size());
        assertEquals(1, reloaded.getEmployeeapi().searchName("Jin").object().size());
    }
}
