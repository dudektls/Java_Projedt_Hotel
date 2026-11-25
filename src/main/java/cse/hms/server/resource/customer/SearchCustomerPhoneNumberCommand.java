package cse.hms.server.command.customer;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.customer.CustomerRead;

public final class SearchCustomerPhoneNumberCommand extends Command<CustomerRead> {
    private final String phoneNumber;

    public SearchCustomerPhoneNumberCommand(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<CustomerRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getCustomerapi().searchPhoneNumber(phoneNumber);
    }
}
