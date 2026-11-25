package cse.hms.server.command.bill;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.bills.BillRead;
import java.util.List;

public final class SearchBillsByRoomIdCommand extends Command<List<BillRead>> {
    private final int roomId;

    public SearchBillsByRoomIdCommand(int roomId) {
        this.roomId = roomId;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<BillRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getBillsapi().searchByRoomId(roomId);
    }

    @Override protected String target() { return Integer.toString(roomId); }
}
