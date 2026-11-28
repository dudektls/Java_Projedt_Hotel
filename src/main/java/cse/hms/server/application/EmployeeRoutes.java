package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.employee.CreateEmployeeCommand;
import cse.hms.server.command.employee.DeleteEmployeeCommand;
import cse.hms.server.command.employee.ReadEmployeeCommand;
import cse.hms.server.command.employee.SearchEmployeeLastNameCommand;
import cse.hms.server.command.employee.SearchEmployeeNameCommand;
import cse.hms.server.command.employee.UpdateEmployeeCommand;
import cse.hms.server.resource.employee.EmployeeCreateRecord;

/** Employee API 경로를 등록한다. */
final class EmployeeRoutes extends Routes {
    EmployeeRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("employee.create", (data, s) -> {
            ResultRecord<EmployeeCreateRecord> req = read(data, EmployeeCreateRecord.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new CreateEmployeeCommand(req.object())) : req;
        });
        routes.put("employee.read", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess()
                    ? commands.execute(token(s), new ReadEmployeeCommand(req.object().id())) : req;
        });
        routes.put("employee.update", (data, s) -> {
            ResultRecord<UpdateByIdRequest> req = read(data, UpdateByIdRequest.class);
            if (!req.isSuccess()) return req;
            ResultRecord<EmployeeCreateRecord> value = read(req.object().value(),
                    EmployeeCreateRecord.class);
            return value.isSuccess() ? commands.execute(token(s),
                    new UpdateEmployeeCommand(req.object().id(), value.object())) : value;
        });
        routes.put("employee.delete", (data, s) -> {
            ResultRecord<IdRequest> req = read(data, IdRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new DeleteEmployeeCommand(req.object().id())) : req;
        });
    
        routes.put("employee.search.lastName", (data, s) -> {
            ResultRecord<SearchStringRequest> req = read(data, SearchStringRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchEmployeeLastNameCommand(req.object().value())) : req;
        });
        routes.put("employee.search.name", (data, s) -> {
            ResultRecord<SearchStringRequest> req = read(data, SearchStringRequest.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new SearchEmployeeNameCommand(req.object().value())) : req;
        });

    }
}
