package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiClientTest {
    @Test
    void sendsAndReceivesTheDocumentedEnvelope() throws Exception {
        // 준비: 명세서 형식의 응답을 돌려주는 임시 서버
        try (ServerSocket server = new ServerSocket(0)) {
            CompletableFuture<JsonNode> received = CompletableFuture.supplyAsync(() -> {
                try (Socket peer = server.accept();
                     BufferedReader input = new BufferedReader(new InputStreamReader(
                             peer.getInputStream(), StandardCharsets.UTF_8));
                     BufferedWriter output = new BufferedWriter(new OutputStreamWriter(
                             peer.getOutputStream(), StandardCharsets.UTF_8))) {
                    JsonNode request = ApiClient.JSON.readTree(input.readLine());
                    output.write("{\"requestId\":" + request.path("requestId").longValue()
                            + ",\"path\":\"auth.login\",\"code\":200,\"error\":null,"
                            + "\"data\":\"test-token\",\"message\":\"SUCCESS\"}");
                    output.newLine();
                    output.flush();
                    return request;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            // 실행: 로그인 요청을 보내고 서버 응답을 받는다
            try (ApiClient client = new ApiClient("127.0.0.1", server.getLocalPort())) {
                JsonNode data = ApiClient.JSON.createObjectNode()
                        .put("loginId", "staff01").put("password", "1234");
                JsonNode response = client.request("auth.login", data).get(5, TimeUnit.SECONDS);
                JsonNode request = received.get(5, TimeUnit.SECONDS);

                // 검증: 경로, 데이터, 요청 번호와 토큰 응답을 확인한다
                assertTrue(request.path("requestId").canConvertToLong());
                assertEquals("auth.login", request.path("path").asText());
                assertEquals("staff01", request.path("data").path("loginId").asText());
                assertFalse(request.has("token"));
                assertEquals(request.path("requestId"), response.path("requestId"));
                assertEquals("test-token", response.path("data").asText());
            }
        }
    }
}
