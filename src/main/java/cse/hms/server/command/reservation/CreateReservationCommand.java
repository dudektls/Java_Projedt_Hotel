package cse.hms.server.command.reservation;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationRead;

public final class CreateReservationCommand extends Command<ReservationRead> {
    private final ReservationCreateRecord value;

    public CreateReservationCommand(ReservationCreateRecord value) { this.value = value; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<ReservationRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        if (value == null) return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        if (!resources.getCustomerapi().read(value.customerId()).isSuccess()
                || !resources.getEmployeeapi().read(value.employeeId()).isSuccess()
                || !resources.getRoomapi().read(value.roomId()).isSuccess()) {
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        int reservationId = resources.getReservationapi().getNextId();
        ResultCode code = resources.getReservationapi().create(value);
        return code == ResultCode.SUCCESS
                ? resources.getReservationapi().read(reservationId)
                : new ResultRecord<>(code);
    }
}
