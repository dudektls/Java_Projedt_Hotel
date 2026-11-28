package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestDataBuilderTest {
    @Test
    void buildsNestedUpdateAndOptionalCreditNumber() throws Exception {
        // 준비: 예약 수정에서 중첩 값과 선택 필드를 사용한다
        JsonNode template = ApiClient.JSON.readTree("""
                {"id":3001,"value":{"guestsNumber":2,"creditNumber":"4111","checkIn":"2026-11-01T15:00"}}
                """);
        Map<String, String> inputs = Map.of("id", "3001", "value.guestsNumber", "3",
                "value.checkIn", "2026-11-02T15:00");

        // 실행
        JsonNode data = RequestDataBuilder.build(template, inputs, Set.of("value.creditNumber"));

        // 검증
        assertEquals(3001, data.path("id").asInt());
        assertEquals(3, data.path("value").path("guestsNumber").asInt());
        assertTrue(data.path("value").path("creditNumber").isNull());
        assertEquals("2026-11-02T15:00", data.path("value").path("checkIn").asText());
    }

    @Test
    void keepsArrayBooleanAndNumberTypes() throws Exception {
        // 준비
        JsonNode template = ApiClient.JSON.readTree("""
                {"items":[{"foodId":901,"quantity":2}],"available":true,"paidAmount":0}
                """);
        Map<String, String> inputs = Map.of("items", "[{\"foodId\":901,\"quantity\":3}]",
                "available", "false", "paidAmount", "1500.50");

        // 실행
        JsonNode data = RequestDataBuilder.build(template, inputs);

        // 검증
        assertTrue(data.path("items").isArray());
        assertEquals(3, data.path("items").get(0).path("quantity").asInt());
        assertFalse(data.path("available").asBoolean());
        assertEquals(0, data.path("paidAmount").decimalValue()
                .compareTo(new java.math.BigDecimal("1500.50")));
    }

    @Test
    void rejectsMissingOrFractionalIdentifier() throws Exception {
        // 준비
        JsonNode template = ApiClient.JSON.readTree("{\"id\":11,\"value\":\"Hong\"}");

        // 실행·검증
        assertThrows(IllegalArgumentException.class,
                () -> RequestDataBuilder.build(template, Map.of("id", "11")));
        assertThrows(IllegalArgumentException.class,
                () -> RequestDataBuilder.build(template, Map.of("id", "1.5", "value", "Hong")));
    }

    @Test
    void validatesReportDates() throws Exception {
        // 준비: 모든 보고서가 사용하는 기간 요청
        JsonNode template = ApiClient.JSON.readTree("{\"from\":\"2026-11-01\",\"to\":\"2026-11-30\"}");

        // 실행·검증
        JsonNode valid = RequestDataBuilder.build(template,
                Map.of("from", "2026-11-01", "to", "2026-11-30"));
        assertEquals("2026-11-01", valid.path("from").asText());
        assertThrows(IllegalArgumentException.class, () -> RequestDataBuilder.build(template,
                Map.of("from", "2026-12-01", "to", "2026-11-30")));
        assertThrows(IllegalArgumentException.class, () -> RequestDataBuilder.build(template,
                Map.of("from", "11/01/2026", "to", "2026-11-30")));
    }

    @Test
    void requiresReservationAndRoomForRoomService() throws Exception {
        // 준비
        JsonNode template = ApiClient.JSON.readTree("""
                {"serviceType":"ROOM_SERVICE","reservationId":3001,"roomId":11}
                """);

        // 실행·검증
        assertThrows(IllegalArgumentException.class, () -> RequestDataBuilder.build(template,
                Map.of("serviceType", "ROOM_SERVICE"), Set.of("reservationId", "roomId")));
        JsonNode restaurant = RequestDataBuilder.build(template,
                Map.of("serviceType", "RESTAURANT"), Set.of("reservationId", "roomId"));
        assertTrue(restaurant.path("reservationId").isNull());
        assertTrue(restaurant.path("roomId").isNull());
    }
}
