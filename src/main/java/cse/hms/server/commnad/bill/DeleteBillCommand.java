package cse.hms.server.command.bill;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;


public final class DeleteBillCommand extends Command<Void> {
    private final int id;

    public DeleteBillCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getBillsapi().delete(id));
    }

    @Override protected String target() { return Integer.toString(id); }
}
