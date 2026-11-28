package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.room.AvailableRoomsCommand;
import cse.hms.server.command.room.CreateRoomCommand;
import cse.hms.server.command.room.DeleteRoomCommand;
import cse.hms.server.command.room.ReadRoomCommand;
import cse.hms.server.command.room.SearchRoomNumberCommand;
import cse.hms.server.command.room.UpdateRoomCommand;
import cse.hms.server.resource.room.RoomCreateRecord;

/** Room API 경로를 등록한다. */
final class RoomRoutes extends Routes {
    RoomRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("room.create", (data, s) -> {
            ResultRecord<RoomCreateRecord> req = read(data, RoomCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateRoomCommand(req.object())) : req;
        });
        routes.put("room.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new ReadRoomCommand(req.object().id())) : req;
        });
        routes.put("room.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<RoomCreateRecord> value = read(req.object().value(),
                    RoomCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateRoomCommand(req.object().id(), value.object())) : value;
        });
        routes.put("room.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteRoomCommand(req.object().id())) : req;
        });
        routes.put("room.search.number", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchRoomNumberCommand(req.object().id())) : req;
        });
        routes.put("room.available", (data, s) ->
                commands.execute(token(s), new AvailableRoomsCommand()));
    
    }
}
