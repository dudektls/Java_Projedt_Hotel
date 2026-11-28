package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.ResultCode;
import java.io.IOException;

/** Resource API 경로를 등록한다. */
final class ResourceRoutes extends Routes {
    ResourceRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("resource.save", (data, s) -> {
            try {
                return new ResultRecord<>(resources.save());
            } catch (IOException e) {
                return new ResultRecord<>(ResultCode.STORAGE_ERROR);
            }
        });
    
    }
}
