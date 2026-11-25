package cse.hms.server.command.reservation;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.food.OrderRead;
import java.util.List;

public final class SearchFoodOrdersByReservationIdCommand extends Command<List<OrderRead>> {
    private final int reservationId;

    public SearchFoodOrdersByReservationIdCommand(int reservationId) {
        this.reservationId = reservationId;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<OrderRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getFoodapi().searchOrdersByReservationId(reservationId);
    }

    @Override protected String target() { return Integer.toString(reservationId); }
}
