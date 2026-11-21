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
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.stream.Stream;

public class InputManager {

    private final Path directory;
    private final Path passwordKeyPath;
    private final Path encryptionKeyPath;

    public InputManager() {
        this(Path.of("datas"), Path.of(System.getProperty("user.home"), ".hms_project"));
    }

    InputManager(Path directory, Path keyDirectory){
        this.directory = directory;
        passwordKeyPath = keyDirectory.resolve("password.key");
        encryptionKeyPath = keyDirectory.resolve("encryption.key");
    }

    String read(Class<?> type) throws IOException {
        if (type == null) {
            throw new IllegalArgumentException("읽을 데이터 유형이 없습니다");
        }
        Path path = directory.resolve(type.getSimpleName() + ".json");
        if (Files.notExists(path)) {
            return null;                       // 아직 저장된 데이터 없음
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    byte[] readPasswordKey() throws IOException {
        return readKey(passwordKeyPath, false);
    }

    byte[] readEncryptionKey() throws IOException {
        return readKey(encryptionKeyPath, true);
    }

    boolean hasSavedData() throws IOException {
        if(Files.notExists(directory)){
            return false;
        }
        try(Stream<Path> files = Files.list(directory)){
            return files.anyMatch(path -> path.getFileName().toString().endsWith(".json"));
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    private byte[] readKey(Path path, boolean encryption) throws IOException {
        if(Files.notExists(path)){
            return null;
        }
        try {
            byte[] key = Base64.getDecoder().decode(Files.readString(path, StandardCharsets.UTF_8).strip());
            if(key.length != 32 && (!encryption || (key.length != 16 && key.length != 24))){
                throw new IOException("키 길이가 잘못됨: " + path);
            }
            return key;
        } catch (IllegalArgumentException e) {
            throw new IOException("키 형식이 잘못됨: " + path, e);
        }
    }

}
