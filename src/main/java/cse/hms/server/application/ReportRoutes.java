package cse.hms.server.application;

import cse.hms.server.ResultRecord;
import cse.hms.server.command.CommandAPI;
import cse.hms.server.protocol.ProtocolAPI;
import cse.hms.server.resource.ResourceAPI;
import cse.hms.server.command.report.ExceptionReportCommand;
import cse.hms.server.command.report.FoodRevenueReportCommand;
import cse.hms.server.command.report.ForecastReportCommand;
import cse.hms.server.command.report.OccupancyReportCommand;
import cse.hms.server.command.report.ReportRange;
import cse.hms.server.command.report.RoomRevenueReportCommand;

/** Report API 경로를 등록한다. */
final class ReportRoutes extends Routes {
    ReportRoutes(CommandAPI commands, ResourceAPI resources, ProtocolAPI protocol) {
        super(commands, resources, protocol);
    }

    @Override
    void register(RouteRegistry routes) {
        routes.put("report.occupancy", (data, s) -> {
            ResultRecord<ReportRange> req = read(data, ReportRange.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new OccupancyReportCommand(req.object())) : req;
        });
        routes.put("report.occupancy.forecast", (data, s) -> {
            ResultRecord<ReportRange> req = read(data, ReportRange.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new ForecastReportCommand(req.object())) : req;
        });
        routes.put("report.exception", (data, s) -> {
            ResultRecord<ReportRange> req = read(data, ReportRange.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new ExceptionReportCommand(req.object())) : req;
        });
        routes.put("report.revenue.room", (data, s) -> {
            ResultRecord<ReportRange> req = read(data, ReportRange.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new RoomRevenueReportCommand(req.object())) : req;
        });
        routes.put("report.revenue.food", (data, s) -> {
            ResultRecord<ReportRange> req = read(data, ReportRange.class);
            return req.isSuccess() ? commands.execute(token(s),
                    new FoodRevenueReportCommand(req.object())) : req;
        });
    
    }
}
