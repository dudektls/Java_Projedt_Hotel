package cse.hms.server.command.employee;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeRead;

public final class ReadEmployeeCommand extends Command<EmployeeRead> {
    private final int id;

    public ReadEmployeeCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<EmployeeRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getEmployeeapi().read(id);
    }

    @Override protected String target() { return Integer.toString(id); }
}
