/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.iomanager;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cse.hms.server.ResultCode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Properties;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
class EncryptionManager {
    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private final ObjectMapper mapper;
    private final InputManager inputManager;
    private final OutputManager outputManager;
    private final Path envPath;
    private final SecureRandom random = new SecureRandom();
    private final SecretKey key;

    EncryptionManager(InputManager inputManager, OutputManager outputManager) throws IOException {
        this(inputManager, outputManager, Path.of(".env"));
    }

    EncryptionManager(InputManager inputManager, OutputManager outputManager,
            Path envPath) throws IOException {
        this.inputManager = inputManager;
        this.outputManager = outputManager;
        this.envPath = envPath;
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        key = new SecretKeySpec(loadOrCreateKey(), "AES");
    }

    private byte[] readEnvKey() throws IOException {
        if(Files.notExists(envPath)){
            return null;
        }
        Properties env = new Properties();
        try(InputStream in = Files.newInputStream(envPath)){
            env.load(in);
        }
        String encoded = env.getProperty("AES_KEY");
        if(encoded == null || encoded.isBlank()){
            throw new IOException(".env 파일에 AES_KEY가 없습니다");
        }
        try {
            byte[] raw = Base64.getDecoder().decode(encoded.strip());
            if(raw.length != 16 && raw.length != 24 && raw.length != 32){
                throw new IOException("AES_KEY 길이가 잘못되었습니다");
            }
            return raw;
        } catch (IllegalArgumentException e) {
            throw new IOException("AES_KEY 형식이 잘못되었습니다", e);
        }
    }

    private byte[] loadOrCreateKey() throws IOException {
        byte[] envKey = readEnvKey();
        byte[] storedKey = inputManager.readEncryptionKey();
        if(envKey != null){
            if(storedKey == null){
                ResultCode result = outputManager.saveEncryptionKey(envKey);
                if(result == ResultCode.CONFLICT){
                    storedKey = inputManager.readEncryptionKey();
                } else if(result == ResultCode.SUCCESS){
                    storedKey = envKey;
                } else if(result != ResultCode.SUCCESS){
                    throw new IOException("암호화 키 저장 실패: " + result);
                }
            }
            if(storedKey == null){
                throw new IOException("저장된 암호화 키를 읽을 수 없습니다");
            }
            if(storedKey != null && !MessageDigest.isEqual(envKey, storedKey)){
                throw new IOException(".env와 저장된 암호화 키가 다릅니다");
            }
            return envKey;
        }
        if(storedKey != null){
            return storedKey;
        }
        if(inputManager.hasSavedData()){
            throw new IOException("저장된 데이터의 암호화 키가 없습니다");
        }
        byte[] newKey = new byte[32];
        random.nextBytes(newKey);
        ResultCode result = outputManager.saveEncryptionKey(newKey);
        if(result == ResultCode.CONFLICT){
            byte[] existing = inputManager.readEncryptionKey();
            if(existing != null){
                return existing;
            }
        }
        if(result != ResultCode.SUCCESS){
            throw new IOException("암호화 키 저장 실패: " + result);
        }
        return newKey;
    }

    private String toJson(Object data) throws IOException {
        try {
            return mapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IOException("JSON 변환 실패", e);
        }
    }

    private <T> T fromJson(String jsonData, Class<T> type) throws IOException {
        try {
            T result = mapper.readValue(jsonData, type);
            if(result == null){
                throw new IOException("저장된 JSON 데이터가 비어 있습니다");
            }
            return result;
        } catch (JsonProcessingException e) {
            throw new IOException("JSON 파싱 실패: " + type.getSimpleName(), e);
        }
    }

    private <T> List<T> fromJsonList(String json, Class<T> type) throws IOException {
        if(json == null){
            return new ArrayList<>();
        }
        try {
            JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
            List<T> result = mapper.readValue(json, listType);
            if(result == null){
                throw new IOException("저장된 JSON 목록이 비어 있습니다: " + type.getSimpleName());
            }
            return result;
        } catch (JsonProcessingException e) {
            throw new IOException("JSON 목록 파싱 실패: " + type.getSimpleName(), e);
        }
    }

    private String encrypt(String plain) throws IOException {
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] out = ByteBuffer.allocate(IV_LEN + encrypted.length).put(iv).put(encrypted).array();
            return Base64.getEncoder().encodeToString(out);
        } catch (GeneralSecurityException e) {
            throw new IOException("데이터 암호화 실패", e);
        }
    }

    private String decrypt(String encoded) throws IOException {
        try {
            byte[] stored = Base64.getDecoder().decode(encoded);
            if(stored.length < IV_LEN + TAG_BITS / 8){
                throw new IOException("암호화된 데이터 길이가 잘못되었습니다");
            }
            ByteBuffer buffer = ByteBuffer.wrap(stored);
            byte[] iv = new byte[IV_LEN];
            buffer.get(iv);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);
            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException | GeneralSecurityException e) {
            throw new IOException("데이터 복호화 실패", e);
        }
    }

    <T> ResultCode output(Class<T> type, Object data) throws IOException {
        if(type == null || data == null){
            return ResultCode.INVALID_REQUEST;
        }
        return outputManager.saveFile(type, encrypt(toJson(data)));
    }

    <T> T input(Class<T> type) throws IOException {
        if(type == null){
            throw new IllegalArgumentException("읽을 데이터 유형이 없습니다");
        }
        String stored = inputManager.read(type);
        if(stored == null){
            return null;
        }
        return fromJson(decrypt(stored), type);
    }

    <T> List<T> inputList(Class<T> type) throws IOException {
        if(type == null){
            throw new IllegalArgumentException("읽을 데이터 유형이 없습니다");
        }
        String stored = inputManager.read(type);
        if(stored == null){
            return new ArrayList<>();
        }
        return fromJsonList(decrypt(stored), type);
    }
}
