package cse.hms.server.command.report;

import java.time.LocalDate;

/** 리포트 조회 기간. */
public record ReportRange(LocalDate from, LocalDate to) {}
