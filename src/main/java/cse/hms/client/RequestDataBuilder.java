package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.DecimalNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Set;

/** 명세서 요청 예시의 타입에 맞춰 화면 입력을 JSON으로 바꾼다. */
final class RequestDataBuilder {
    private RequestDataBuilder() { }

    static JsonNode build(JsonNode template, Map<String, String> inputs) throws IOException {
        return build(template, inputs, Set.of());
    }

    static JsonNode build(JsonNode template, Map<String, String> inputs,
            Set<String> optionalFields) throws IOException {
        if (template == null || template.isNull()) return NullNode.instance;
        if (!template.isObject()) throw new IllegalArgumentException("요청 예시가 객체가 아닙니다.");
        ObjectNode result = ApiClient.JSON.createObjectNode();
        addFields(result, template, "", inputs, optionalFields);
        if (result.has("from") && result.has("to")) {
            try {
                LocalDate from = LocalDate.parse(result.path("from").asText());
                LocalDate to = LocalDate.parse(result.path("to").asText());
                if (from.isAfter(to)) {
                    throw new IllegalArgumentException("시작일은 종료일보다 늦을 수 없습니다.");
                }
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("날짜는 YYYY-MM-DD 형식으로 입력하세요.", e);
            }
        }
        return result;
    }

    private static void addFields(ObjectNode result, JsonNode template, String prefix,
            Map<String, String> inputs, Set<String> optionalFields) throws IOException {
        var fields = template.fields();
        while (fields.hasNext()) {
            var field = fields.next();
            String key = field.getKey();
            String fullKey = prefix + key;
            JsonNode sample = field.getValue();
            if (sample.isObject()) {
                ObjectNode nested = result.putObject(key);
                addFields(nested, sample, fullKey + ".", inputs, optionalFields);
                continue;
            }
            String text = inputs.getOrDefault(fullKey, "").trim();
            if (text.isEmpty()) {
                if (sample.isNull() || optionalFields.contains(fullKey)) {
                    result.putNull(key);
                    continue;
                }
                throw new IllegalArgumentException(fullKey + "을(를) 입력하세요.");
            }
            if (sample.isArray()) {
                JsonNode array = ApiClient.JSON.readTree(text);
                if (!array.isArray()) throw new IllegalArgumentException(fullKey + ": JSON 배열을 입력하세요.");
                result.set(key, array);
            } else if (sample.isBoolean()) {
                if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException(fullKey + ": true 또는 false를 입력하세요.");
                }
                result.set(key, BooleanNode.valueOf(Boolean.parseBoolean(text)));
            } else if (sample.isNumber()) {
                try {
                    if (key.equals("id") || key.endsWith("Id") || key.equals("roomNumber")
                            || key.equals("guestsNumber") || key.equals("lateCheckOutExtraNights")) {
                        result.set(key, IntNode.valueOf(Integer.parseInt(text)));
                    } else {
                        result.set(key, DecimalNode.valueOf(new BigDecimal(text)));
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(fullKey + ": 숫자 형식을 확인하세요.", e);
                }
            } else {
                result.set(key, TextNode.valueOf(text));
            }
        }
        if ("ROOM_SERVICE".equals(result.path("serviceType").asText())
                && (result.path("reservationId").isNull() || result.path("roomId").isNull())) {
            throw new IllegalArgumentException("객실 서비스에는 예약 번호와 객실 번호가 필요합니다.");
        }
    }
}
