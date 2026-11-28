package cse.hms.server.command.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RoomRevenueReport(
        LocalDate from,
        LocalDate to,
        BigDecimal totalRevenue,
        List<RevenueDay> days
) {
    public record RevenueDay(LocalDate date, BigDecimal revenue) {}
}
