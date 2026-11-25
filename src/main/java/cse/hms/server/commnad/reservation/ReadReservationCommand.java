package cse.hms.server.command.reservation;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.reservation.ReservationRead;

public final class ReadReservationCommand extends Command<ReservationRead> {
    private final int id;

    public ReadReservationCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<ReservationRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getReservationapi().read(id);
    }

    @Override protected String target() { return Integer.toString(id); }
}
