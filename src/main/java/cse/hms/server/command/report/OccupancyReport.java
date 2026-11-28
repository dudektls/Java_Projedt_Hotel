package cse.hms.server.command.report;

import java.time.LocalDate;
import java.util.List;

public record OccupancyReport(
        LocalDate from,
        LocalDate to,
        int totalRooms,
        double averageRate,
        List<OccupancyDay> days
) {
    public record OccupancyDay(LocalDate date, int occupiedRooms, double rate) {}
}
