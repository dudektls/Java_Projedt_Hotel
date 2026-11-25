package cse.hms.server.command;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.log.LogAPI;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.employee.EmployeeRead;

/** 권한 검사, 실행, 로그 기록의 순서를 고정한다. */
public abstract class Command<T> {
    protected abstract Permission requiredPermission();

    protected abstract ResultRecord<T> run(ResourceAPI resources, PermissionAPI permissions,
            String token);

    protected String target() {
        return "-";
    }

    final ResultRecord<T> execute(ResourceAPI resources, PermissionAPI permissions,
            LogAPI logs, String token) {
        ResultRecord<Integer> session = permissions.employeeId(token);
        Integer actorId = session.isSuccess() ? session.object() : null;
        ResultRecord<T> result;
        if (!session.isSuccess()) {
            result = new ResultRecord<>(session.code());
        } else {
            ResultRecord<EmployeeRead> actor = resources.getEmployeeapi().read(actorId);
            ResultCode access = actor.isSuccess()
                    ? permissions.check(token, actor.object(), requiredPermission())
                    : ResultCode.UNAUTHENTICATED;
            result = access == ResultCode.SUCCESS
                    ? run(resources, permissions, token) : new ResultRecord<>(access);
        }
        ResultCode logged = logs.record(getClass().getSimpleName(), actorId, target(), result.code());
        return logged == ResultCode.SUCCESS ? result : new ResultRecord<>(logged);
    }

    protected static ResultRecord<Void> result(ResultCode code) {
        return new ResultRecord<>(code);
    }
}
