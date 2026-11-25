package cse.hms.server.command.auth;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;

public final class LogoutCommand extends Command<Void> {
    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(permissions.logout(token));
    }
}
