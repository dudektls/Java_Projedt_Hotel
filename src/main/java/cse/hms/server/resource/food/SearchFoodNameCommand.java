package cse.hms.server.command.food;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.food.FoodRead;
import java.util.List;

public final class SearchFoodNameCommand extends Command<List<FoodRead>> {
    private final String name;

    public SearchFoodNameCommand(String name) {
        this.name = name;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<FoodRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getFoodapi().searchName(name);
    }
}
