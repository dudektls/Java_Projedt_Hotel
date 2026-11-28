package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.bill.CreateBillCommand;
import cse.hms.server.command.bill.CreateCheckoutBillCommand;
import cse.hms.server.command.bill.CreateMealBillCommand;
import cse.hms.server.command.bill.DeleteBillCommand;
import cse.hms.server.command.bill.ReadBillCommand;
import cse.hms.server.command.bill.SearchBillsByReservationIdCommand;
import cse.hms.server.command.bill.SearchBillsByRoomIdCommand;
import cse.hms.server.command.bill.UpdateBillCommand;
import cse.hms.server.resource.bills.BillCreateRecord;

/** Bill API 경로를 등록한다. */
final class BillRoutes extends Routes {
    BillRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("bill.create", (data, s) -> {
            ResultRecord<BillCreateRecord> req = read(data, BillCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateBillCommand(req.object())) : req;
        });
        routes.put("bill.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new ReadBillCommand(req.object().id())) : req;
        });
        routes.put("bill.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<BillCreateRecord> value = read(req.object().value(),
                    BillCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateBillCommand(req.object().id(), value.object())) : value;
        });
        routes.put("bill.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteBillCommand(req.object().id())) : req;
        });
        routes.put("bill.create.meal", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new CreateMealBillCommand(req.object().id())) : req;
        });
        routes.put("bill.create.checkout", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new CreateCheckoutBillCommand(req.object().id())) : req;
        });
        routes.put("bill.searchByReservationId", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchBillsByReservationIdCommand(req.object().id())) : req;
        });
        routes.put("bill.searchByRoomId", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchBillsByRoomIdCommand(req.object().id())) : req;
        });
    
    }
}
