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
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Base64;

class OutputManager {

    private final Path directory;
    private final Path passwordKeyPath;
    private final Path encryptionKeyPath;

    OutputManager() {
        this(Path.of("datas"), Path.of(System.getProperty("user.home"), ".hms_project"));
    }

    OutputManager(Path directory, Path keyDirectory){
        this.directory = directory;
        passwordKeyPath = keyDirectory.resolve("password.key");
        encryptionKeyPath = keyDirectory.resolve("encryption.key");
    }

    ResultCode saveFile(Class<?> type, String data) {
        if (type == null || data == null) {
            return ResultCode.INVALID_REQUEST;
        }
        try {
            Files.createDirectories(directory);
            Path path = directory.resolve(type.getSimpleName() + ".json");
            Path temporary = Files.createTempFile(directory, type.getSimpleName(), ".tmp");
            try {
                Files.writeString(temporary, data, StandardCharsets.UTF_8);
                try {
                    Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
            return ResultCode.SUCCESS;
        } catch (IOException e) {
            return ResultCode.STORAGE_ERROR;
        }
    }

    ResultCode savePasswordKey(byte[] key) {
        return saveKey(passwordKeyPath, key, false);
    }

    ResultCode saveEncryptionKey(byte[] key) {
        return saveKey(encryptionKeyPath, key, true);
    }

    private ResultCode saveKey(Path path, byte[] key, boolean encryption) {
        if(key == null || (key.length != 32
                && (!encryption || (key.length != 16 && key.length != 24)))){
            return ResultCode.INVALID_REQUEST;
        }
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, Base64.getEncoder().encodeToString(key),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return ResultCode.SUCCESS;
        } catch (FileAlreadyExistsException e) {
            return ResultCode.CONFLICT;
        } catch (IOException e) {
            return ResultCode.STORAGE_ERROR;
        }
    }

}
