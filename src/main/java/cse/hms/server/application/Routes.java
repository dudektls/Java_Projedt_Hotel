package cse.hms.server.application;

import com.fasterxml.jackson.databind.JsonNode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.communication.Session;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;

/** 도메인별 라우트가 요청 역직렬화와 세션 토큰 처리를 공유한다. */
abstract class Routes {
    protected final CommandAPI commands;
    protected final ResourceAPI resources;
    private final ProtocolAPI protocol;

    Routes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        this.commands = commands;
        this.resources = resources;
        this.protocol = protocol;
    }

    abstract void register(RouteRegistry routes);

    protected String token(Session session) {
        return session == null ? null : session.token();
    }

    protected <T> ResultRecord<T> read(JsonNode data, Class<T> type) {
        return protocol.readData(data, type);
    }
}
