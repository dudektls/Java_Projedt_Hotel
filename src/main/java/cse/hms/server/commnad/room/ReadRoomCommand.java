package cse.hms.server.command.room;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.room.RoomRead;

public final class ReadRoomCommand extends Command<RoomRead> {
    private final int id;

    public ReadRoomCommand(int id) { this.id = id; }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<RoomRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getRoomapi().read(id);
    }

    @Override protected String target() { return Integer.toString(id); }
}
