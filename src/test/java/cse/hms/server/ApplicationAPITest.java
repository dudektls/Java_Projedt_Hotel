package cse.hms.server.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import cse.hms.server.ResultCode;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationAPITest {

    @TempDir Path directory;
    private ApplicationAPI application;
    private final ObjectMapper mapper = new ObjectMapper();

    @AfterEach
    void tearDown() {
        if (application != null) {
            application.stop();
        }
    }

    @Test
    void loginStoresTokenOnSessionAndSubsequentCommandsAreAuthenticated() throws Exception {
        // 준비
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            // 실행: 로그인은 토큰을 응답하고 서버 세션에 저장한다
            send(out, "{\"requestId\":1,\"path\":\"auth.login\","
                    + "\"data\":{\"loginId\":\"manager\",\"password\":\"manager-secret\"}}");
            JsonNode loginResponse = mapper.readTree(in.readLine());

            // 실행: 두 번째 요청은 토큰을 보내지 않지만 서버 세션 덕분에 통과한다
            send(out, "{\"requestId\":2,\"path\":\"room.available\",\"data\":null}");
            JsonNode listResponse = mapper.readTree(in.readLine());

            // 검증
            assertEquals(200, loginResponse.get("code").asInt());
            assertTrue(loginResponse.get("error").isNull());
            assertFalse(loginResponse.get("data").asText().isBlank());

            assertEquals(2, listResponse.get("requestId").asLong());
            assertEquals(200, listResponse.get("code").asInt());
            assertEquals(1, listResponse.get("data").size());
            assertEquals(101, listResponse.get("data").get(0).get("roomNumber").asInt());
        }
    }

    @Test
    void unauthenticatedCommandReturns401BeforeLogin() throws Exception {
        // 준비
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            // 실행
            send(out, "{\"requestId\":9,\"path\":\"room.available\",\"data\":null}");
            JsonNode response = mapper.readTree(in.readLine());

            // 검증
            assertEquals(401, response.get("code").asInt());
            assertEquals("UNAUTHENTICATED", response.get("error").asText());
        }
    }

    @Test
    void unknownPathReturnsNotFound() throws Exception {
        // 준비
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            // 실행: 로그인 후 미등록 경로를 호출한다
            send(out, "{\"requestId\":1,\"path\":\"auth.login\","
                    + "\"data\":{\"loginId\":\"manager\",\"password\":\"manager-secret\"}}");
            in.readLine();
            send(out, "{\"requestId\":2,\"path\":\"no.such.path\",\"data\":null}");
            JsonNode response = mapper.readTree(in.readLine());

            // 검증
            assertEquals(404, response.get("code").asInt());
            assertEquals("NOT_FOUND", response.get("error").asText());
        }
    }

    @Test
    void malformedJsonYieldsInvalidRequestResponse() throws Exception {
        // 준비
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            // 실행
            send(out, "not-json");
            JsonNode response = mapper.readTree(in.readLine());

            // 검증
            assertEquals(400, response.get("code").asInt());
            assertEquals("INVALID_REQUEST", response.get("error").asText());
        }
    }

    @Test
    void logoutClearsSessionTokenAndSubsequentCommandFails() throws Exception {
        // 준비
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            send(out, "{\"requestId\":1,\"path\":\"auth.login\","
                    + "\"data\":{\"loginId\":\"manager\",\"password\":\"manager-secret\"}}");
            in.readLine();

            // 실행
            send(out, "{\"requestId\":2,\"path\":\"auth.logout\",\"data\":null}");
            JsonNode logout = mapper.readTree(in.readLine());
            send(out, "{\"requestId\":3,\"path\":\"room.available\",\"data\":null}");
            JsonNode after = mapper.readTree(in.readLine());

            // 검증
            assertEquals(200, logout.get("code").asInt());
            assertEquals(401, after.get("code").asInt());
        }
    }

    @Test
    void createCustomerFlowsThroughQueueAndProtocol() throws Exception {
        // 준비
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            send(out, "{\"requestId\":1,\"path\":\"auth.login\","
                    + "\"data\":{\"loginId\":\"manager\",\"password\":\"manager-secret\"}}");
            in.readLine();

            // 실행: 고객 생성 후 조회로 저장을 확인한다
            send(out, "{\"requestId\":2,\"path\":\"customer.create\","
                    + "\"data\":{\"lastName\":\"Park\",\"phoneNumber\":\"010-0000-0000\","
                    + "\"address\":\"Busan\",\"name\":\"Min\"}}");
            JsonNode create = mapper.readTree(in.readLine());
            send(out, "{\"requestId\":3,\"path\":\"customer.read\",\"data\":{\"id\":0}}");
            JsonNode read = mapper.readTree(in.readLine());

            // 검증
            assertEquals(200, create.get("code").asInt());
            assertEquals(200, read.get("code").asInt());
            assertEquals("Park", read.get("data").get("lastName").asText());
            assertEquals("010-0000-0000", read.get("data").get("phoneNumber").asText());
        }
    }

    @Test
    void customerAndEmployeeSearchRoutesReturnMatchingRecords() throws Exception {
        startApplicationWithSeedData();

        try (Socket socket = clientSocket();
                BufferedReader in = reader(socket);
                BufferedWriter out = writer(socket)) {
            send(out, "{\"requestId\":1,\"path\":\"auth.login\","
                    + "\"data\":{\"loginId\":\"manager\",\"password\":\"manager-secret\"}}");
            assertEquals(200, mapper.readTree(in.readLine()).path("code").asInt());
            send(out, "{\"requestId\":2,\"path\":\"customer.create\","
                    + "\"data\":{\"lastName\":\"Park\",\"phoneNumber\":\"010-0000-0000\","
                    + "\"address\":\"Busan\",\"name\":\"Min\"}}");
            assertEquals(200, mapper.readTree(in.readLine()).path("code").asInt());

            String[][] cases = {
                    {"customer.search.lastName", "Park", "lastName", "Park"},
                    {"customer.search.name", "Min", "name", "Min"},
                    {"employee.search.lastName", "Kim", "lastName", "Kim"},
                    {"employee.search.name", "Manager", "name", "Manager"}
            };
            for (int i = 0; i < cases.length; i++) {
                String[] row = cases[i];
                send(out, mapper.writeValueAsString(mapper.createObjectNode()
                        .put("requestId", i + 3).put("path", row[0])
                        .set("data", mapper.createObjectNode().put("value", row[1]))));
                JsonNode response = mapper.readTree(in.readLine());
                assertEquals(200, response.path("code").asInt(), row[0]);
                assertEquals(1, response.path("data").size(), row[0]);
                assertEquals(row[3], response.path("data").get(0).path(row[2]).asText(), row[0]);
            }
        }
    }

    private void startApplicationWithSeedData() throws IOException {
        application = new ApplicationAPI(directory.resolve("data"),
                directory.resolve("keys"),
                directory.resolve("missing.env"),
                directory.resolve("commands.log"));
        assertEquals(ResultCode.SUCCESS, application.getResourceapi().getEmployeeapi()
                .create(new EmployeeCreateRecord("manager-secret", "manager",
                        "Kim", "Manager", true)));
        assertEquals(ResultCode.SUCCESS, application.getResourceapi().getRoomapi()
                .create(new RoomCreateRecord(101, new BigDecimal("100"),
                        new BigDecimal("100"), null, false)));
        assertEquals(ResultCode.SUCCESS, application.start(0));
        assertNotNull(application.localPort());
    }

    private Socket clientSocket() throws IOException {
        return new Socket("127.0.0.1", application.localPort());
    }

    private BufferedReader reader(Socket socket) throws IOException {
        return new BufferedReader(new InputStreamReader(socket.getInputStream(),
                StandardCharsets.UTF_8));
    }

    private BufferedWriter writer(Socket socket) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(),
                StandardCharsets.UTF_8));
    }

    private void send(BufferedWriter out, String line) throws IOException {
        out.write(line);
        out.newLine();
        out.flush();
    }
}
