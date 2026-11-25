package cse.hms.server.command.bill;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;


public final class CreateCheckoutBillCommand extends Command<Void> {
    private final int reservationId;

    public CreateCheckoutBillCommand(int reservationId) {
        this.reservationId = reservationId;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.createCheckoutBill(reservationId));
    }

    @Override protected String target() { return Integer.toString(reservationId); }
}
