package cse.hms.server.command;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.auth.LoginCommand;
import cse.hms.server.log.LogAPI;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import java.util.Objects;

/** 명령 객체의 생성 및 실행을 조정한다. */
class CommandManager {
    private final ResourceAPI resources;
    private final PermissionAPI permissions;
    private final LogAPI logs;

    CommandManager(ResourceAPI resources, PermissionAPI permissions, LogAPI logs) {
        this.resources = Objects.requireNonNull(resources);
        this.permissions = Objects.requireNonNull(permissions);
        this.logs = Objects.requireNonNull(logs);
    }

    <T> ResultRecord<T> execute(String token, Command<T> command) {
        return command == null ? new ResultRecord<>(ResultCode.INVALID_REQUEST)
                : command.execute(resources, permissions, logs, token);
    }

    ResultRecord<String> login(String loginId, String password) {
        return new LoginCommand(loginId, password).execute(resources, permissions, logs);
    }
}
