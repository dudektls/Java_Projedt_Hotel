package cse.hms.server.command.policy;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.policy.PolicyRead;

public final class ReadPolicyCommand extends Command<PolicyRead> {
    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<PolicyRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return new ResultRecord<>(resources.getPolicyapi().read());
    }
}
