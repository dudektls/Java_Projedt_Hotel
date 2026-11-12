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
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class InputManager {

    private final ObjectMapper mapper;
    private final Path directory;

    public InputManager() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        directory = Path.of("datas");
    }

    String read(Class<?> type) {
        if (type == null) {
            return null;
        }
        Path path = directory.resolve(type.getSimpleName() + ".json");
        if (Files.notExists(path)) {
            return null;                       // 아직 저장된 데이터 없음
        }
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("파일 읽기 실패: " + path, e);
        }
    }

}
