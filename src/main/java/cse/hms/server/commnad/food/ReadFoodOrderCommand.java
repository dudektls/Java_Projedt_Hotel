package cse.hms.server.command.food;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.food.OrderRead;

public final class ReadFoodOrderCommand extends Command<OrderRead> {
    private final int id;

    public ReadFoodOrderCommand(int id) {
        this.id = id;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<OrderRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getFoodapi().readOrder(id);
    }

    @Override protected String target() { return Integer.toString(id); }
}
