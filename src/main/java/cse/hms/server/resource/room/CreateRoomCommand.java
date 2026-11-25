package cse.hms.server.command.room;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.room.RoomCreateRecord;

public final class CreateRoomCommand extends Command<Void> {
    private final RoomCreateRecord value;

    public CreateRoomCommand(RoomCreateRecord value) { this.value = value; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<Void> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return result(resources.getRoomapi().create(value));
    }
}
