package cse.hms.server.command.reservation;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.reservation.ReservationCreateRecord;

public final class UpdateReservationCommand extends Command<Void> {
    private final int id;
    private final ReservationCreateRecord value;

    public UpdateReservationCommand(int id, ReservationCreateRecord value) {
        this.id = id;
        this.value = value;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        if (value == null) return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        if (!resources.getCustomerapi().read(value.customerId()).isSuccess()
                || !resources.getEmployeeapi().read(value.employeeId()).isSuccess()
                || !resources.getRoomapi().read(value.roomId()).isSuccess()) {
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return result(resources.getReservationapi().update(id, value));
    }

    @Override protected String target() { return Integer.toString(id); }
}
