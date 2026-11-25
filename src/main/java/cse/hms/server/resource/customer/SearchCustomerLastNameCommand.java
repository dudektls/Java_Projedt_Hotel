package cse.hms.server.command.customer;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.customer.CustomerRead;
import java.util.List;

public final class SearchCustomerLastNameCommand extends Command<List<CustomerRead>> {
    private final String lastName;

    public SearchCustomerLastNameCommand(String lastName) {
        this.lastName = lastName;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<CustomerRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getCustomerapi().searchLastName(lastName);
    }
}
