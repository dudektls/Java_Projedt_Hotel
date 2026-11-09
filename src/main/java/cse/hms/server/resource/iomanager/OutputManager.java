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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import cse.hms.server.ResultCode;

class OutputManager {

    private final ObjectMapper mapper;
    private final Path directory;

    OutputManager() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        directory = Path.of("datas");
    }

    ResultCode saveFile(Class<?> type, Object data) throws IOException {
        if (type == null || data == null) {
            return ResultCode.INVALID_REQUEST;
        }
        try {
            Files.createDirectories(directory);
            Path path = directory.resolve(type.getSimpleName() + ".json");

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(path.toFile(), data);

            return ResultCode.SUCCESS;
        } catch (IOException e) {
            return ResultCode.STORAGE_ERROR;
        }
    }

}
