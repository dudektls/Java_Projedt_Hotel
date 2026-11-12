/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.iomanager;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 7.
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import cse.hms.server.ResultCode;
import java.nio.charset.StandardCharsets;

class OutputManager {

    private final Path directory;

    OutputManager() {
        directory = Path.of("datas");
    }

    ResultCode saveFile(Class<?> type, String data) {
        if (type == null || data == null) {
            return ResultCode.INVALID_REQUEST;
        }
        try {
            Files.createDirectories(directory);
            Path path = directory.resolve(type.getSimpleName() + ".json");

            Files.writeString(path, data, StandardCharsets.UTF_8);

            return ResultCode.SUCCESS;
        } catch (IOException e) {
            return ResultCode.STORAGE_ERROR;
        }
    }

}
