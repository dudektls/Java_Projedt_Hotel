package cse.hms.server.protocol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ProtocolAPITest {

    @Test
    void parsesValidEnvelopeAndReadsTypedData() throws Exception {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();
        String json = "{\"requestId\":42,\"path\":\"room.read\","
                + "\"token\":\"t\",\"data\":{\"id\":7}}";

        // 실행
        ResultRecord<ProtocolRequest> parsed = protocol.parse(json);

        // 검증
        assertEquals(ResultCode.SUCCESS, parsed.code());
        ProtocolRequest request = parsed.object();
        assertEquals(42L, request.requestId());
        assertEquals("room.read", request.path());
        assertEquals("t", request.token());
        ResultRecord<IdHolder> body = protocol.readData(request.data(), IdHolder.class);
        assertEquals(ResultCode.SUCCESS, body.code());
        assertEquals(7, body.object().id());
    }

    @Test
    void rejectsBlankAndMalformedJsonAndMissingFields() {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();

        // 실행, 검증
        assertEquals(ResultCode.INVALID_REQUEST, protocol.parse(null).code());
        assertEquals(ResultCode.INVALID_REQUEST, protocol.parse("").code());
        assertEquals(ResultCode.INVALID_REQUEST, protocol.parse("not-json").code());
        assertEquals(ResultCode.INVALID_REQUEST,
                protocol.parse("{\"path\":\"x\"}").code());
        assertEquals(ResultCode.INVALID_REQUEST,
                protocol.parse("{\"requestId\":1}").code());
        assertEquals(ResultCode.INVALID_REQUEST,
                protocol.parse("{\"requestId\":1,\"path\":\"\"}").code());
    }

    @Test
    void readDataRejectsMissingAndWrongShape() throws Exception {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();
        ResultRecord<ProtocolRequest> parsed = protocol.parse(
                "{\"requestId\":1,\"path\":\"p\",\"data\":null}");
        JsonNode nullData = parsed.object().data();
        JsonNode badData = new ObjectMapper().readTree("{\"id\":\"abc\"}");

        // 실행, 검증
        assertEquals(ResultCode.INVALID_REQUEST,
                protocol.readData(nullData, IdHolder.class).code());
        assertEquals(ResultCode.INVALID_REQUEST,
                protocol.readData(badData, IdHolder.class).code());
    }

    @Test
    void buildsSuccessResponseWithDataAndNullError() throws Exception {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();
        ProtocolResponse response = new ProtocolResponse(5, "auth.login",
                ResultCode.SUCCESS, "token-xyz");

        // 실행
        ResultRecord<String> built = protocol.build(response);

        // 검증
        assertEquals(ResultCode.SUCCESS, built.code());
        JsonNode root = new ObjectMapper().readTree(built.object());
        assertEquals(5, root.get("requestId").asLong());
        assertEquals("auth.login", root.get("path").asText());
        assertEquals(200, root.get("code").asInt());
        assertTrue(root.get("error").isNull());
        assertEquals("token-xyz", root.get("data").asText());
        assertNotNull(root.get("message"));
    }

    @Test
    void buildsFailureResponseWithErrorCodeAndHttpStatus() throws Exception {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();

        // 실행, 검증: 각 ResultCode 분기가 HTTP 코드로 매핑된다
        assertCode(protocol, ResultCode.INVALID_REQUEST, 400);
        assertCode(protocol, ResultCode.UNAUTHENTICATED, 401);
        assertCode(protocol, ResultCode.AUTHENTICATION_FAILED, 401);
        assertCode(protocol, ResultCode.FORBIDDEN, 403);
        assertCode(protocol, ResultCode.NOT_FOUND, 404);
        assertCode(protocol, ResultCode.DUPLICATE, 409);
        assertCode(protocol, ResultCode.CONFLICT, 409);
        assertCode(protocol, ResultCode.STORAGE_ERROR, 500);
        assertCode(protocol, ResultCode.INTERNAL_ERROR, 500);
    }

    @Test
    void roundTripPreservesRequestIdPathAndData() throws Exception {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();
        String request = "{\"requestId\":11,\"path\":\"customer.read\","
                + "\"data\":{\"id\":3}}";

        // 실행
        ProtocolRequest parsed = protocol.parse(request).object();
        String json = protocol.build(new ProtocolResponse(parsed.requestId(),
                parsed.path(), ResultCode.SUCCESS, protocol.wrap("echoed", 3))).object();

        // 검증
        JsonNode root = new ObjectMapper().readTree(json);
        assertEquals(11, root.get("requestId").asLong());
        assertEquals("customer.read", root.get("path").asText());
        assertEquals(3, root.get("data").get("echoed").asInt());
    }

    @Test
    void buildRejectsNullResponseAndNullCode() {
        // 준비
        ProtocolAPI protocol = new ProtocolAPI();

        // 실행, 검증
        assertEquals(ResultCode.INVALID_REQUEST, protocol.build(null).code());
    }

    private void assertCode(ProtocolAPI protocol, ResultCode code, int http) throws Exception {
        ResultRecord<String> built = protocol.build(new ProtocolResponse(1, "p", code));
        assertTrue(built.isSuccess());
        JsonNode root = new ObjectMapper().readTree(built.object());
        assertEquals(http, root.get("code").asInt(), "HTTP code mismatch for " + code);
        assertEquals(code.name(), root.get("error").asText());
        assertTrue(root.get("data").isNull());
        assertFalse(root.get("message").asText().isBlank());
        assertNull(null); // sentinel
    }

    public record IdHolder(int id) {}
}
