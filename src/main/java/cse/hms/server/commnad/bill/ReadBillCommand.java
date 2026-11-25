package cse.hms.server.command.bill;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillRead;

public final class ReadBillCommand extends Command<BillRead> {
    private final int id;

    public ReadBillCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<BillRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getBillsapi().read(id);
    }

    @Override protected String target() { return Integer.toString(id); }
}
