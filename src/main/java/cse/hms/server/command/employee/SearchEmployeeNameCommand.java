package cse.hms.server.command.employee;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeRead;
import java.util.List;

public final class SearchEmployeeNameCommand extends Command<List<EmployeeRead>> {
    private final String name;

    public SearchEmployeeNameCommand(String name) {
        this.name = name;
    }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<List<EmployeeRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getEmployeeapi().searchName(name);
    }
}
