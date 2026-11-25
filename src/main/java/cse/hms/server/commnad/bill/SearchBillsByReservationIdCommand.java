package cse.hms.server.command.bill;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillRead;
import java.util.List;

public final class SearchBillsByReservationIdCommand extends Command<List<BillRead>> {
    private final int reservationId;

    public SearchBillsByReservationIdCommand(int reservationId) {
        this.reservationId = reservationId;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<BillRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getBillsapi().searchByReservationId(reservationId);
    }

    @Override protected String target() { return Integer.toString(reservationId); }
}
