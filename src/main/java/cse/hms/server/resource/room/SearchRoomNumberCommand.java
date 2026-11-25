package cse.hms.server.command.room;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.resource.room.RoomRead;

public final class SearchRoomNumberCommand extends Command<RoomRead> {
    private final int roomNumber;

    public SearchRoomNumberCommand(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    @Override protected Permission requiredPermission() { return Permission.STAFF; }

    @Override protected ResultRecord<RoomRead> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return resources.getRoomapi().searchRoomNumber(roomNumber);
    }

    @Override protected String target() { return Integer.toString(roomNumber); }
}
