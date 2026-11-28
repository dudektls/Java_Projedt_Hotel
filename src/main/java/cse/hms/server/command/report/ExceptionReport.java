package cse.hms.server.command.report;

import java.math.BigDecimal;
import java.util.List;

public record ExceptionReport(List<ExceptionItem> items) {
    public record ExceptionItem(
            String type,
            String target,
            BigDecimal baseValue,
            BigDecimal changedValue,
            String reason
    ) {}
}
