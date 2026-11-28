package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.food.CreateFoodCommand;
import cse.hms.server.command.food.CreateFoodOrderCommand;
import cse.hms.server.command.food.DeleteFoodCommand;
import cse.hms.server.command.food.DeleteFoodOrderCommand;
import cse.hms.server.command.food.ReadFoodCommand;
import cse.hms.server.command.food.ReadFoodOrderCommand;
import cse.hms.server.command.food.SearchFoodNameCommand;
import cse.hms.server.command.food.UpdateFoodCommand;
import cse.hms.server.command.food.UpdateFoodOrderCommand;
import cse.hms.server.resource.food.FoodCreateRecord;
import cse.hms.server.resource.food.OrderCreateRecord;

/** Food API 경로를 등록한다. */
final class FoodRoutes extends Routes {
    FoodRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("food.create", (data, s) -> {
            ResultRecord<FoodCreateRecord> req = read(data, FoodCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateFoodCommand(req.object())) : req;
        });
        routes.put("food.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new ReadFoodCommand(req.object().id())) : req;
        });
        routes.put("food.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<FoodCreateRecord> value = read(req.object().value(),
                    FoodCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateFoodCommand(req.object().id(), value.object())) : value;
        });
        routes.put("food.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteFoodCommand(req.object().id())) : req;
        });
        routes.put("food.search.name", (data, s) -> {
            ResultRecord<SearchStringRequest> req = read(data, SearchStringRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchFoodNameCommand(req.object().value())) : req;
        });
        routes.put("food.order.create", (data, s) -> {
            ResultRecord<OrderCreateRecord> req = read(data, OrderCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateFoodOrderCommand(req.object())) : req;
        });
        routes.put("food.order.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new ReadFoodOrderCommand(req.object().id())) : req;
        });
        routes.put("food.order.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<OrderCreateRecord> value = read(req.object().value(),
                    OrderCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateFoodOrderCommand(req.object().id(), value.object())) : value;
        });
        routes.put("food.order.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteFoodOrderCommand(req.object().id())) : req;
        });
    
    }
}
