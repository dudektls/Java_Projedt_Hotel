package cse.hms.server.command.report;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;

public final class ForecastReportCommand extends Command<ForecastReport> {
    private final ReportRange range;

    public ForecastReportCommand(ReportRange range) { this.range = range; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<ForecastReport> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return range == null ? new ResultRecord<>(ResultCode.INVALID_REQUEST)
                : new ReportManager(resources).occupancyForecast(range);
    }
}
