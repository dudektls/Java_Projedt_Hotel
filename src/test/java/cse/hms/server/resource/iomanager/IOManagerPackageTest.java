/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.iomanager;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.MetaDatas;
import cse.hms.server.resource.room.RoomRead;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IOManagerPackageTest {

    @TempDir
    Path directory;

    private EncryptionManager manager(Path envPath) throws IOException {
        return new EncryptionManager(new InputManager(directory.resolve("datas"),
                directory.resolve("keys")), new OutputManager(directory.resolve("datas"),
                directory.resolve("keys")), envPath);
    }

    private RoomRead room(){
        return new RoomRead(101, BigDecimal.TEN, BigDecimal.TEN, null, false, 3);
    }

    @Test
    void createsLocalKeyAndLoadsEncryptedList() throws IOException {
        Path envPath = directory.resolve("missing.env");
        EncryptionManager first = manager(envPath);
        assertEquals(List.of(), first.inputList(RoomRead.class));
        assertNull(first.input(RoomRead.class));
        assertEquals(ResultCode.INVALID_REQUEST, first.output(RoomRead.class, null));
        assertEquals(ResultCode.SUCCESS, first.output(RoomRead.class, List.of(room())));
        assertTrue(Files.exists(directory.resolve("keys/encryption.key")));
        String saved = Files.readString(directory.resolve("datas/RoomRead.json"));
        assertFalse(saved.contains("roomNumber"));
        assertEquals(List.of(room()), manager(envPath).inputList(RoomRead.class));
    }

    @Test
    void damagedFileFailsInsteadOfLoadingEmptyList() throws IOException {
        Path envPath = directory.resolve("missing.env");
        EncryptionManager io = manager(envPath);
        assertEquals(ResultCode.SUCCESS, io.output(RoomRead.class, List.of(room())));
        Files.writeString(directory.resolve("datas/RoomRead.json"), "invalid",
                StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> manager(envPath).inputList(RoomRead.class));
    }

    @Test
    void invalidJsonShapeReportsAnIoFailure() throws IOException {
        EncryptionManager io = manager(directory.resolve("missing.env"));
        assertEquals(ResultCode.SUCCESS, io.output(RoomRead.class, "wrong shape"));
        assertThrows(IOException.class, () -> io.inputList(RoomRead.class));
        assertThrows(IllegalArgumentException.class, () -> io.inputList(null));
    }

    @Test
    void missingKeyDoesNotReplaceAnExistingDataKey() throws IOException {
        Path envPath = directory.resolve("missing.env");
        EncryptionManager io = manager(envPath);
        assertEquals(ResultCode.SUCCESS, io.output(RoomRead.class, List.of(room())));
        Path keyPath = directory.resolve("keys/encryption.key");
        Files.delete(keyPath);
        assertThrows(IOException.class, () -> manager(envPath));
        assertFalse(Files.exists(keyPath));
    }

    @Test
    void envKeyRemainsUsableAfterEnvFileIsRemoved() throws IOException {
        Path envPath = directory.resolve(".env");
        byte[] key = new byte[16];
        java.util.Arrays.fill(key, (byte) 7);
        Files.writeString(envPath, "AES_KEY=" + Base64.getEncoder().encodeToString(key),
                StandardCharsets.UTF_8);
        EncryptionManager io = manager(envPath);
        assertEquals(ResultCode.SUCCESS, io.output(RoomRead.class, List.of(room())));
        Files.delete(envPath);
        assertEquals(List.of(room()), manager(envPath).inputList(RoomRead.class));
    }

    @Test
    void conflictingEnvKeyDoesNotReplaceSavedKey() throws IOException {
        Path envPath = directory.resolve(".env");
        EncryptionManager io = manager(directory.resolve("missing.env"));
        assertEquals(ResultCode.SUCCESS, io.output(RoomRead.class, List.of(room())));
        Path keyPath = directory.resolve("keys/encryption.key");
        String savedKey = Files.readString(keyPath);
        byte[] other = new byte[16];
        java.util.Arrays.fill(other, (byte) 7);
        Files.writeString(envPath, "AES_KEY=" + Base64.getEncoder().encodeToString(other),
                StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> manager(envPath));
        assertEquals(savedKey, Files.readString(keyPath));
        assertEquals(List.of(room()), manager(directory.resolve("missing.env"))
                .inputList(RoomRead.class));
    }

    @Test
    void writeFailureUsesStorageErrorAndInvalidInputUsesInvalidRequest() throws IOException {
        Path file = directory.resolve("not-directory");
        Files.writeString(file, "file", StandardCharsets.UTF_8);
        OutputManager output = new OutputManager(file, directory.resolve("keys"));
        assertEquals(ResultCode.INVALID_REQUEST, output.saveFile(null, "data"));
        assertEquals(ResultCode.STORAGE_ERROR, output.saveFile(RoomRead.class, "data"));
    }

    @Test
    void apiKeepsSingleObjectAndListAfterRestart() throws IOException {
        Path datas = directory.resolve("datas");
        Path keys = directory.resolve("keys");
        Path env = directory.resolve("missing.env");
        IOManagerAPI first = new IOManagerAPI(datas, keys, env);
        MetaDatas metaData = new MetaDatas(1, 2, 3, 4, 5, 6, 7);
        assertNull(first.loadOne(MetaDatas.class));
        assertEquals(List.of(), first.load(RoomRead.class));
        assertEquals(ResultCode.SUCCESS, first.save(MetaDatas.class, metaData));
        assertEquals(ResultCode.SUCCESS, first.save(RoomRead.class, List.of(room())));

        IOManagerAPI loaded = new IOManagerAPI(datas, keys, env);
        assertEquals(metaData, loaded.loadOne(MetaDatas.class));
        assertEquals(List.of(room()), loaded.load(RoomRead.class));
    }

    @Test
    void modifiedCiphertextAndWrongKeyFailToDecrypt() throws IOException {
        Path env = directory.resolve("missing.env");
        EncryptionManager io = manager(env);
        assertEquals(ResultCode.SUCCESS, io.output(RoomRead.class, List.of(room())));
        Path dataPath = directory.resolve("datas/RoomRead.json");
        String saved = Files.readString(dataPath);
        byte[] encrypted = Base64.getDecoder().decode(saved);
        encrypted[encrypted.length - 1] ^= 1;
        Files.writeString(dataPath, Base64.getEncoder().encodeToString(encrypted));
        assertThrows(IOException.class, () -> manager(env).inputList(RoomRead.class));

        Files.writeString(dataPath, saved);
        byte[] wrongKey = new byte[32];
        java.util.Arrays.fill(wrongKey, (byte) 9);
        Files.writeString(directory.resolve("keys/encryption.key"),
                Base64.getEncoder().encodeToString(wrongKey));
        assertThrows(IOException.class, () -> manager(env).inputList(RoomRead.class));
    }

    @Test
    void rejectsBadStoredKeyAndBadEnvKey() throws IOException {
        Path keyPath = directory.resolve("keys/encryption.key");
        Files.createDirectories(keyPath.getParent());
        Files.writeString(keyPath, "not base64");
        assertThrows(IOException.class, () -> manager(directory.resolve("missing.env")));

        Files.delete(keyPath);
        Path env = directory.resolve(".env");
        Files.writeString(env, "AES_KEY=invalid key", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> manager(env));
        assertFalse(Files.exists(keyPath));
    }

    @Test
    void passwordKeyIsStoredOnceAndValidated() throws IOException {
        IOManagerAPI io = new IOManagerAPI(directory.resolve("datas"),
                directory.resolve("keys"), directory.resolve("missing.env"));
        byte[] key = new byte[32];
        java.util.Arrays.fill(key, (byte) 3);
        assertNull(io.loadPasswordKey());
        assertEquals(ResultCode.INVALID_REQUEST, io.savePasswordKey(new byte[16]));
        assertEquals(ResultCode.SUCCESS, io.savePasswordKey(key));
        assertEquals(ResultCode.CONFLICT, io.savePasswordKey(key));
        org.junit.jupiter.api.Assertions.assertArrayEquals(key,
                new IOManagerAPI(directory.resolve("datas"), directory.resolve("keys"),
                        directory.resolve("missing.env")).loadPasswordKey());

        Files.writeString(directory.resolve("keys/password.key"), "invalid key");
        assertThrows(IOException.class, () -> io.loadPasswordKey());
    }
}
