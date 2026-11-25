package cse.hms.server.log;

import cse.hms.server.ResultCode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Objects;

/** 로그 파일 생성과 기록을 처리한다. */
class LogManager {
    private final Path file;

    LogManager(Path file) {
        this.file = Objects.requireNonNull(file);
    }

    synchronized ResultCode record(String command, Integer employeeId,
            String target, ResultCode result) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            String line = Instant.now() + "\t" + safe(command) + "\t"
                    + (employeeId == null ? "-" : employeeId) + "\t"
                    + safe(target) + "\t" + result + System.lineSeparator();
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return ResultCode.SUCCESS;
        } catch (IOException e) {
            return ResultCode.STORAGE_ERROR;
        }
    }

    private String safe(String value) {
        return value == null ? "-" : value.replaceAll("[\\r\\n\\t]", "_");
    }
}
