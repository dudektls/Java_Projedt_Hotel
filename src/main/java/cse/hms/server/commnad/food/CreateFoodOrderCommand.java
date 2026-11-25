package cse.hms.server.command.food;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.food.OrderCreateRecord;

public final class CreateFoodOrderCommand extends Command<Void> {
    private final OrderCreateRecord order;

    public CreateFoodOrderCommand(OrderCreateRecord order) {
        this.order = order;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.createFoodOrder(order));
    }
}
