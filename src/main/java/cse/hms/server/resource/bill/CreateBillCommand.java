package cse.hms.server.command.bill;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillCreateRecord;

public final class CreateBillCommand extends Command<Void> {
    private final BillCreateRecord value;

    public CreateBillCommand(BillCreateRecord value) { this.value = value; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getBillsapi().create(value));
    }
}
