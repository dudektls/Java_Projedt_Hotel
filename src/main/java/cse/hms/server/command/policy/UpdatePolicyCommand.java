package cse.hms.server.command.policy;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.policy.PolicyRead;

public final class UpdatePolicyCommand extends Command<Void> {
    private final PolicyRead policy;

    public UpdatePolicyCommand(PolicyRead policy) {
        this.policy = policy;
    }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return policy == null ? result(cse.hms.server.ResultCode.INVALID_REQUEST)
                : result(resources.getPolicyapi().update(policy));
    }
}
