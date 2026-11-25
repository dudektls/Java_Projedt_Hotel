package cse.hms.server.command;

import cse.hms.server.ResultRecord;
import cse.hms.server.log.LogAPI;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;

/** 프로토콜 계층에서 사용하는 명령 진입점. */
public class CommandAPI {
    private final CommandManager manager;

    public CommandAPI(ResourceAPI resources, PermissionAPI permissions, LogAPI logs) {
        manager = new CommandManager(resources, permissions, logs);
    }

    public CommandAPI(ResourceAPI resources, LogAPI logs) {
        this(resources, new PermissionAPI(), logs);
    }

    public <T> ResultRecord<T> execute(String token, Command<T> command) {
        return manager.execute(token, command);
    }

    public ResultRecord<String> login(String loginId, String password) {
        return manager.login(loginId, password);
    }
}
