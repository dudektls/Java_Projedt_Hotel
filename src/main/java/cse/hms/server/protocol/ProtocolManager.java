package cse.hms.server.protocol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.LinkedHashMap;
import java.util.Map;

/** JSON 생성, 파싱, 유효 검사를 담당한다. */
class ProtocolManager {
    private final ObjectMapper mapper;

    ProtocolManager() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    ResultRecord<ProtocolRequest> parse(String json) {
        if (json == null || json.isBlank()) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        try {
            JsonNode root = mapper.readTree(json);
            return validate(root);
        } catch (Exception e) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
    }

    private ResultRecord<ProtocolRequest> validate(JsonNode root) {
        if (root == null || !root.isObject()) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        JsonNode idNode = root.get("requestId");
        if (idNode == null || !idNode.canConvertToLong()) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        JsonNode pathNode = root.get("path");
        if (pathNode == null || !pathNode.isTextual() || pathNode.asText().isBlank()) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        JsonNode tokenNode = root.get("token");
        String token = tokenNode != null && tokenNode.isTextual() ? tokenNode.asText() : null;
        JsonNode data = root.get("data");
        return new ResultRecord<>(new ProtocolRequest(
                idNode.asLong(), pathNode.asText(), token, data));
    }

    ResultRecord<String> build(ProtocolResponse response) {
        if (response == null || response.code() == null) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        try {
            ObjectNode root = mapper.createObjectNode();
            root.put("requestId", response.requestId());
            root.put("path", response.path());
            root.put("code", httpCode(response.code()));
            root.put("error", response.code() == ResultCode.SUCCESS ? null : response.code().name());
            root.set("data", mapper.valueToTree(response.data()));
            root.put("message", response.message() != null
                    ? response.message() : defaultMessage(response.code()));
            return new ResultRecord<>(mapper.writeValueAsString(root));
        } catch (Exception e) {
            return new ResultRecord<>(ResultCode.INTERNAL_ERROR);
        }
    }

    <T> ResultRecord<T> readData(JsonNode data, Class<T> type) {
        if (data == null || data.isNull()) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        try {
            return new ResultRecord<>(mapper.treeToValue(data, type));
        } catch (Exception e) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
    }

    Map<String, Object> wrap(String key, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(key, value);
        return map;
    }

    private int httpCode(ResultCode code) {
        return switch (code) {
            case SUCCESS -> 200;
            case INVALID_REQUEST, INVALID_RANGE -> 400;
            case UNAUTHENTICATED, AUTHENTICATION_FAILED -> 401;
            case FORBIDDEN -> 403;
            case NOT_FOUND -> 404;
            case DUPLICATE, CONFLICT -> 409;
            case STORAGE_ERROR, INTERNAL_ERROR -> 500;
        };
    }

    private String defaultMessage(ResultCode code) {
        return switch (code) {
            case SUCCESS -> "OK";
            case INVALID_REQUEST -> "요청 형식이 올바르지 않습니다";
            case INVALID_RANGE -> "값이 허용 범위를 벗어났습니다";
            case UNAUTHENTICATED -> "로그인이 필요합니다";
            case AUTHENTICATION_FAILED -> "로그인 정보가 일치하지 않습니다";
            case FORBIDDEN -> "작업 권한이 없습니다";
            case NOT_FOUND -> "대상을 찾을 수 없습니다";
            case DUPLICATE -> "이미 존재하는 값입니다";
            case CONFLICT -> "현재 상태와 충돌합니다";
            case STORAGE_ERROR -> "저장 중 오류가 발생했습니다";
            case INTERNAL_ERROR -> "내부 오류가 발생했습니다";
        };
    }
}
