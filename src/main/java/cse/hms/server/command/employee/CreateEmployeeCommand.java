package cse.hms.server.command.employee;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeCreateRecord;

public final class CreateEmployeeCommand extends Command<Void> {
    private final EmployeeCreateRecord value;

    public CreateEmployeeCommand(EmployeeCreateRecord value) { this.value = value; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getEmployeeapi().create(value));
    }
}
