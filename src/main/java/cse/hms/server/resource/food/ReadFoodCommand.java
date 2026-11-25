package cse.hms.server.command.food;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.food.FoodRead;

public final class ReadFoodCommand extends Command<FoodRead> {
    private final int id;

    public ReadFoodCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<FoodRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getFoodapi().read(id);
    }

    @Override protected String target() { return Integer.toString(id); }
}
