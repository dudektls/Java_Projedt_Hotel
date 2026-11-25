package cse.hms.server.command.room;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.room.RoomRead;
import java.util.List;

public final class AvailableRoomsCommand extends Command<List<RoomRead>> {
    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<List<RoomRead>> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getRoomapi().availableRooms();
    }
}
