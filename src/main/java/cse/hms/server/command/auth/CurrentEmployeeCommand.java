package cse.hms.server.command.auth;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeRead;

/** 현재 세션의 직원 정보를 돌려준다. */
public final class CurrentEmployeeCommand extends Command<EmployeeRead> {
    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<EmployeeRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        ResultRecord<Integer> id = permissions.employeeId(token);
        return id.isSuccess() ? resources.getEmployeeapi().read(id.object())
                : new ResultRecord<>(id.code());
    }
}
