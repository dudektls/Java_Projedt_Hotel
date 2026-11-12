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
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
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

    private final ObjectMapper mapper;
    private final InputManager inputManager;
    private final OutputManager outputManager;

    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private final SecureRandom random = new SecureRandom();
    private final SecretKey key;

    public EncryptionManager(InputManager inputManager, OutputManager outputManager) {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        this.inputManager = inputManager;
        this.outputManager = outputManager;

        Properties env = new Properties();
        try (FileInputStream in = new FileInputStream(".env")) {
            env.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(".env 파일을 읽을 수 없음", e);
        }

        String b64 = env.getProperty("AES_KEY");
        if (b64 == null || b64.isBlank()) {
            throw new IllegalStateException("AES_KEY 없음");
        }

        byte[] raw = Base64.getDecoder().decode(b64.strip());
        if (raw.length != 16 && raw.length != 24 && raw.length != 32) {
            throw new IllegalStateException("AES 키 길이가 잘못됨: " + raw.length + "바이트");
        }
        this.key = new SecretKeySpec(raw, "AES");
    }

    private String toJson(Object data) {
        if (data == null) {
            return null;
        }
        try {
            return mapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON 변환 실패", e);
        }
    }

    private <T> T fromJson(String jsonData, Class<T> type) {
        if (jsonData == null) {
            return null;
        }
        try {
            return mapper.readValue(jsonData, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON 파싱 실패", e);
        }
    }

    private <T> List<T> fromJsonList(String json, Class<T> type) {
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
            return mapper.readValue(json, listType);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON 파싱 실패", e);
        }
    }

    private String encrypt(String plain) {
        if (plain == null) {
            return null;
        }
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));

            byte[] out = ByteBuffer.allocate(IV_LEN + ct.length).put(iv).put(ct).array();
            return Base64.getEncoder().encodeToString(out);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("암호화 실패", e);
        }
    }

    private String decrypt(String encoded) {
        if (encoded == null) {
            return null;
        }
        try {
            ByteBuffer buf = ByteBuffer.wrap(Base64.getDecoder().decode(encoded));
            byte[] iv = new byte[IV_LEN];
            buf.get(iv);
            byte[] ct = new byte[buf.remaining()];
            buf.get(ct);

            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("복호화 실패 (키가 다르거나 데이터가 변조됨)", e);
        }
    }

    <T> ResultCode output(Class<T> type, Object object) {
        String json = toJson(object);
        String encryptJson = encrypt(json);
        return outputManager.saveFile(type, encryptJson);
    }

    <T> T input(Class<T> type) {
        String encryptJson = inputManager.read(type);
        String json = decrypt(encryptJson);
        return fromJson(json, type);
    }

    <T> List<T> inputList(Class<T> type) {
        String encryptJson = inputManager.read(type);
        String json = decrypt(encryptJson);
        return fromJsonList(json, type);
    }

}
