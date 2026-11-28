package cse.hms.server.application;

import com.fasterxml.jackson.databind.JsonNode;
import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.communication.Session;
import java.util.HashMap;
import java.util.Map;

/** 경로 → Route 매핑을 누적한다. 각 도메인 Routes 클래스가 register()로 채운다. */
final class RouteRegistry {
    private final Map<String, Route> routes = new HashMap<>();

    void put(String path, Route route) {
        if (routes.putIfAbsent(path, route) != null) {
            throw new IllegalStateException("중복 라우트: " + path);
        }
    }

    ResultRecord<?> dispatch(String path, JsonNode data, Session session) {
        Route route = routes.get(path);
        if (route == null) {
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        try {
            return route.handle(data, session);
        } catch (RuntimeException e) {
            return new ResultRecord<>(ResultCode.INTERNAL_ERROR);
        }
    }

    int size() {
        return routes.size();
    }
}
