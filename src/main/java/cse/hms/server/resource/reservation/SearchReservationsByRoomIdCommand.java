package cse.hms.server.command.reservation;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.reservation.ReservationRead;
import java.util.List;

public final class SearchReservationsByRoomIdCommand extends Command<List<ReservationRead>> {
    private final int roomId;

    public SearchReservationsByRoomIdCommand(int roomId) {
        this.roomId = roomId;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<ReservationRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getReservationapi().searchByRoomId(roomId);
    }

    @Override protected String target() { return Integer.toString(roomId); }
}
