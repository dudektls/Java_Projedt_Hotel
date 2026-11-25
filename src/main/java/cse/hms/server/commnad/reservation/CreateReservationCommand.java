package cse.hms.server.command.reservation;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.reservation.ReservationCreateRecord;

public final class CreateReservationCommand extends Command<Void> {
    private final ReservationCreateRecord value;

    public CreateReservationCommand(ReservationCreateRecord value) { this.value = value; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getReservationapi().create(value));
    }
}
