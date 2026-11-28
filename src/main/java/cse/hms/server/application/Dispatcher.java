package cse.hms.server.application;

import com.fasterxml.jackson.databind.JsonNode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.communication.Session;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;

/** 도메인별 라우트를 모아 요청을 분기한다. */
class Dispatcher {
    private final RouteRegistry routes = new RouteRegistry();

    Dispatcher(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        new AuthRoutes(commands, resources, protocol).register(routes);
        new EmployeeRoutes(commands, resources, protocol).register(routes);
        new CustomerRoutes(commands, resources, protocol).register(routes);
        new RoomRoutes(commands, resources, protocol).register(routes);
        new ReservationRoutes(commands, resources, protocol).register(routes);
        new FoodRoutes(commands, resources, protocol).register(routes);
        new BillRoutes(commands, resources, protocol).register(routes);
        new PolicyRoutes(commands, resources, protocol).register(routes);
        new ReportRoutes(commands, resources, protocol).register(routes);
        new ResourceRoutes(commands, resources, protocol).register(routes);
    }

    ResultRecord<?> dispatch(String path, JsonNode data, Session session) {
        return routes.dispatch(path, data, session);
    }
}
