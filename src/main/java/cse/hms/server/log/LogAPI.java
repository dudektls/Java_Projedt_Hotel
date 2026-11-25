/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.log;

import cse.hms.server.ResultCode;
import java.nio.file.Path;

/** 명령 로그의 공개 진입점. */
public class LogAPI {
    private final LogManager manager;

    public LogAPI() {
        this(Path.of("logs", "commands.log"));
    }

    public LogAPI(Path file) {
        manager = new LogManager(file);
    }

    public ResultCode record(String command, Integer employeeId,
            String target, ResultCode result) {
        return manager.record(command, employeeId, target, result);
    }
}
