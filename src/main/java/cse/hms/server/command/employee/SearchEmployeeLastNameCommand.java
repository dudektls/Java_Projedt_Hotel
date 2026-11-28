package cse.hms.server.command.employee;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeRead;
import java.util.List;

public final class SearchEmployeeLastNameCommand extends Command<List<EmployeeRead>> {
    private final String lastName;

    public SearchEmployeeLastNameCommand(String lastName) {
        this.lastName = lastName;
    }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<List<EmployeeRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getEmployeeapi().searchLastName(lastName);
    }
}
