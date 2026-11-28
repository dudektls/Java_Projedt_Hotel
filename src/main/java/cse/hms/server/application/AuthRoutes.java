package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.command.auth.CurrentEmployeeCommand;
import cse.hms.server.command.auth.LogoutCommand;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;

/** 로그인과 로그아웃 경로를 등록한다. */
final class AuthRoutes extends Routes {
    AuthRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("auth.login", (data, session) -> {
            ResultRecord<LoginRequest> req = read(data, LoginRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<String> result = commands.login(req.object().loginId(),
                    req.object().password());
            if (result.isSuccess() && session != null) session.setToken(result.object());
            return result;
        });
        routes.put("auth.logout", (data, session) -> {
            ResultRecord<?> result = commands.execute(token(session), new LogoutCommand());
            if (session != null) session.clearToken();
            return result;
        });
        routes.put("auth.me", (data, session) ->
                commands.execute(token(session), new CurrentEmployeeCommand()));
    }
}
