package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.customer.CreateCustomerCommand;
import cse.hms.server.command.customer.DeleteCustomerCommand;
import cse.hms.server.command.customer.ReadCustomerCommand;
import cse.hms.server.command.customer.SearchCustomerLastNameCommand;
import cse.hms.server.command.customer.SearchCustomerNameCommand;
import cse.hms.server.command.customer.SearchCustomerPhoneNumberCommand;
import cse.hms.server.command.customer.UpdateCustomerCommand;
import cse.hms.server.resource.customer.CustomerCreateRecord;

/** Customer API 경로를 등록한다. */
final class CustomerRoutes extends Routes {
    CustomerRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("customer.create", (data, s) -> {
            ResultRecord<CustomerCreateRecord> req = read(data, CustomerCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateCustomerCommand(req.object())) : req;
        });
        routes.put("customer.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new ReadCustomerCommand(req.object().id())) : req;
        });
        routes.put("customer.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<CustomerCreateRecord> value = read(req.object().value(),
                    CustomerCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateCustomerCommand(req.object().id(), value.object())) : value;
        });
        routes.put("customer.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteCustomerCommand(req.object().id())) : req;
        });
        routes.put("customer.search.lastName", (data, s) -> {
            ResultRecord<SearchStringRequest> req = read(data, SearchStringRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchCustomerLastNameCommand(req.object().value())) : req;
        });
        routes.put("customer.search.phone", (data, s) -> {
            ResultRecord<SearchStringRequest> req = read(data, SearchStringRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchCustomerPhoneNumberCommand(req.object().value())) : req;
        });
    
        routes.put("customer.search.name", (data, s) -> {
            ResultRecord<SearchStringRequest> req = read(data, SearchStringRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchCustomerNameCommand(req.object().value())) : req;
        });

    }
}
