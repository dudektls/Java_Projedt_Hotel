package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.reservation.CheckInCommand;
import cse.hms.server.command.reservation.CheckOutCommand;
import cse.hms.server.command.reservation.CreateReservationCommand;
import cse.hms.server.command.reservation.DeleteReservationCommand;
import cse.hms.server.command.reservation.ReadReservationCommand;
import cse.hms.server.command.reservation.SearchFoodOrdersByReservationIdCommand;
import cse.hms.server.command.reservation.SearchReservationsByRoomIdCommand;
import cse.hms.server.command.reservation.UpdateReservationCommand;
import cse.hms.server.resource.reservation.ReservationCreateRecord;

/** Reservation API 경로를 등록한다. */
final class ReservationRoutes extends Routes {
    ReservationRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("reservation.create", (data, s) -> {
            ResultRecord<ReservationCreateRecord> req = read(data, ReservationCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateReservationCommand(req.object())) : req;
        });
        routes.put("reservation.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new ReadReservationCommand(req.object().id())) : req;
        });
        routes.put("reservation.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<ReservationCreateRecord> value = read(req.object().value(),
                    ReservationCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateReservationCommand(req.object().id(), value.object())) : value;
        });
        routes.put("reservation.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteReservationCommand(req.object().id())) : req;
        });
        routes.put("reservation.checkin", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new CheckInCommand(req.object().id())) : req;
        });
        routes.put("reservation.checkout", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new CheckOutCommand(req.object().id())) : req;
        });
        routes.put("reservation.searchByRoomId", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchReservationsByRoomIdCommand(req.object().id())) : req;
        });
        routes.put("reservation.foodOrders", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchFoodOrdersByReservationIdCommand(req.object().id())) : req;
        });
    
    }
}
