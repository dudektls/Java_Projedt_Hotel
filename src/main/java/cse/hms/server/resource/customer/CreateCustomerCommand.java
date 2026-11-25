package cse.hms.server.command.customer;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.customer.CustomerCreateRecord;

public final class CreateCustomerCommand extends Command<Void> {
    private final CustomerCreateRecord value;

    public CreateCustomerCommand(CustomerCreateRecord value) { this.value = value; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getCustomerapi().create(value));
    }
}
