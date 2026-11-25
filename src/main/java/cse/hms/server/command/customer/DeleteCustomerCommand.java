package cse.hms.server.command.customer;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;


public final class DeleteCustomerCommand extends Command<Void> {
    private final int id;

    public DeleteCustomerCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getCustomerapi().delete(id));
    }

    @Override protected String target() { return Integer.toString(id); }
}
