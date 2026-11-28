package cse.hms.server.command.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record FoodRevenueReport(
        LocalDate from,
        LocalDate to,
        BigDecimal totalRevenue,
        Map<String, BigDecimal> byChannel
) {}
