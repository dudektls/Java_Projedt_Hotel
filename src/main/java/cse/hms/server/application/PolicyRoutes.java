package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.policy.ReadPolicyCommand;
import cse.hms.server.command.policy.UpdatePolicyCommand;
import cse.hms.server.resource.policy.PolicyRead;

/** Policy API 경로를 등록한다. */
final class PolicyRoutes extends Routes {
    PolicyRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("policy.read", (data, s) ->
                commands.execute(token(s), new ReadPolicyCommand()));
        routes.put("policy.update", (data, s) -> {
            ResultRecord<PolicyRead> req = read(data, PolicyRead.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new UpdatePolicyCommand(req.object())) : req;
        });
    
    }
}
