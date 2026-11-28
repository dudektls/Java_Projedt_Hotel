package cse.hms.server.command.report;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.command.Command;
import cse.hms.server.permission.Permission;
import cse.hms.server.permission.PermissionAPI;
import cse.hms.server.resource.ResourceAPI;

public final class RoomRevenueReportCommand extends Command<RoomRevenueReport> {
    private final ReportRange range;

    public RoomRevenueReportCommand(ReportRange range) { this.range = range; }

    @Override protected Permission requiredPermission() { return Permission.MANAGER; }

    @Override protected ResultRecord<RoomRevenueReport> run(ResourceAPI resources,
            PermissionAPI permissions, String token) {
        return range == null ? new ResultRecord<>(ResultCode.INVALID_REQUEST)
                : new ReportManager(resources).revenueRoom(range);
    }
}
