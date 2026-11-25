package cse.hms.server.command.food;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.food.FoodCreateRecord;

public final class UpdateFoodCommand extends Command<Void> {
    private final int id;
    private final FoodCreateRecord value;

    public UpdateFoodCommand(int id, FoodCreateRecord value) {
        this.id = id;
        this.value = value;
    }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getFoodapi().update(id, value));
    }

    @Override protected String target() { return Integer.toString(id); }
}
