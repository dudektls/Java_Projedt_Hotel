package cse.hms.server.command.auth;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.log.LogAPI;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;

/** 직원 API로 비밀번호를 확인하고 세션을 발급한다. */
public final class LoginCommand {
    private final String loginId;
    private final String password;

    public LoginCommand(String loginId, String password) {
        this.loginId = loginId;
        this.password = password;
    }

    public ResultRecord<String> execute(ResourceAPI resources, PermissionAPI permissions,
            LogAPI logs) {
        ResultRecord<String> result = permissions.login(resources.getEmployeeapi(), loginId, password);
        ResultCode logged = logs.record(getClass().getSimpleName(), null, "-", result.code());
        if (logged != ResultCode.SUCCESS) {
            if (result.isSuccess()) {
                permissions.logout(result.object());
            }
            return new ResultRecord<>(logged);
        }
        return result;
    }
}
