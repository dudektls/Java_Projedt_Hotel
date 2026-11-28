package cse.hms.server.command.report;

import java.time.LocalDate;
import java.util.List;

public record ForecastReport(
        LocalDate from,
        LocalDate to,
        int totalRooms,
        double averageRate,
        List<ForecastDay> days
) {
    public record ForecastDay(LocalDate date, int reservedRooms, double rate) {}
}
