package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cse.hms.server.ResultCode;
import cse.hms.server.application.ApplicationAPI;
import cse.hms.server.resource.employee.EmployeeCreateRecord;
import cse.hms.server.resource.room.RoomCreateRecord;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientServerIntegrationTest {
    @TempDir Path directory;
    private ApplicationAPI server;

    @AfterEach
    void stopServer() {
        if (server != null) server.stop();
    }

    @Test
    void loginWorkAndLogoutAcrossTheRealServer() throws Exception {
        // 준비: 실제 서버에 관리자와 객실을 등록한다
        server = new ApplicationAPI(directory.resolve("data"), directory.resolve("keys"),
                directory.resolve("missing.env"), directory.resolve("commands.log"));
        assertEquals(ResultCode.SUCCESS, server.getResourceapi().getEmployeeapi()
                .create(new EmployeeCreateRecord("secret", "manager", "Kim", "Manager", true)));
        assertEquals(ResultCode.SUCCESS, server.getResourceapi().getRoomapi()
                .create(new RoomCreateRecord(101, new BigDecimal("100"),
                        new BigDecimal("100"), null, false)));
        assertEquals(ResultCode.SUCCESS, server.start(0));

        // 실행: 실제 클라이언트로 로그인, 객실 조회, 고객 등록, 로그아웃을 호출한다
        try (ApiClient client = new ApiClient("127.0.0.1", server.localPort())) {
            JsonNode login = client.request("auth.login", ApiClient.JSON.createObjectNode()
                    .put("loginId", "manager").put("password", "secret"))
                    .get(5, TimeUnit.SECONDS);
            JsonNode profile = client.request("auth.me", NullNode.instance)
                    .get(5, TimeUnit.SECONDS);
            JsonNode rooms = client.request("room.available", NullNode.instance)
                    .get(5, TimeUnit.SECONDS);
            JsonNode occupancy = client.request("report.occupancy", ApiClient.JSON.createObjectNode()
                    .put("from", "2026-11-01").put("to", "2026-11-01"))
                    .get(5, TimeUnit.SECONDS);
            JsonNode create = client.request("customer.create", ApiClient.JSON.createObjectNode()
                    .put("lastName", "Park").put("phoneNumber", "010-1234-5678")
                    .put("address", "Seoul").put("name", "Min"))
                    .get(5, TimeUnit.SECONDS);
            JsonNode logout = client.request("auth.logout", NullNode.instance)
                    .get(5, TimeUnit.SECONDS);
            JsonNode afterLogout = client.request("room.available", NullNode.instance)
                    .get(5, TimeUnit.SECONDS);

            // 검증: 토큰 발급, 업무 요청, 세션 종료가 명세서 형식으로 동작한다
            assertEquals(200, login.path("code").asInt());
            assertFalse(login.path("data").asText().isBlank());
            assertEquals(200, profile.path("code").asInt());
            assertEquals(0, profile.path("data").path("id").asInt());
            assertTrue(profile.path("data").path("isManager").asBoolean());
            assertEquals(200, rooms.path("code").asInt());
            assertTrue(rooms.path("data").isArray());
            assertEquals(101, rooms.path("data").get(0).path("roomNumber").asInt());
            assertEquals(200, occupancy.path("code").asInt());
            assertEquals(1, occupancy.path("data").path("totalRooms").asInt());
            assertTrue(occupancy.path("data").path("days").isArray());
            assertEquals(200, create.path("code").asInt());
            assertEquals(200, logout.path("code").asInt());
            assertEquals(401, afterLogout.path("code").asInt());
            assertEquals("UNAUTHENTICATED", afterLogout.path("error").asText());
        }
    }

    @Test
    void createdReservationReturnsItsIdAndCanCheckIn() throws Exception {
        server = new ApplicationAPI(directory.resolve("data"), directory.resolve("keys"),
                directory.resolve("missing.env"), directory.resolve("commands.log"));
        assertEquals(ResultCode.SUCCESS, server.getResourceapi().getEmployeeapi()
                .create(new EmployeeCreateRecord("secret", "manager", "Kim", "Manager", true)));
        assertEquals(ResultCode.SUCCESS, server.getResourceapi().getRoomapi()
                .create(new RoomCreateRecord(101, new BigDecimal("100"),
                        new BigDecimal("100"), null, false)));
        assertEquals(ResultCode.SUCCESS, server.start(0));

        try (ApiClient client = new ApiClient("127.0.0.1", server.localPort())) {
            assertEquals(200, client.request("auth.login", ApiClient.JSON.createObjectNode()
                    .put("loginId", "manager").put("password", "secret"))
                    .get(5, TimeUnit.SECONDS).path("code").asInt());
            assertEquals(200, client.request("customer.create", ApiClient.JSON.createObjectNode()
                    .put("lastName", "Park").put("phoneNumber", "010-2222")
                    .put("address", "Seoul").put("name", "Min"))
                    .get(5, TimeUnit.SECONDS).path("code").asInt());
            ObjectNode reservation = ApiClient.JSON.createObjectNode()
                    .put("customerId", 0).put("employeeId", 0).put("roomId", 0)
                    .put("guestsNumber", 2).put("price", 100)
                    .put("reservationStatus", "RESERVED").put("paymentStatus", "UNPAID")
                    .put("checkIn", "2026-11-27T15:00")
                    .put("checkOut", "2026-11-28T11:00")
                    .put("expectedCheckIn", "2026-11-27T15:00")
                    .put("expectedCheckOut", "2026-11-28T11:00");
            reservation.putNull("creditNumber");
            JsonNode created = client.request("reservation.create", reservation)
                    .get(5, TimeUnit.SECONDS);
            assertEquals(200, created.path("code").asInt());
            int reservationId = created.path("data").path("reservationId").asInt(-1);
            assertEquals(0, reservationId);

            JsonNode checkIn = client.request("reservation.checkin",
                    ApiClient.JSON.createObjectNode().put("id", reservationId))
                    .get(5, TimeUnit.SECONDS);
            assertEquals(200, checkIn.path("code").asInt());
            JsonNode read = client.request("reservation.read",
                    ApiClient.JSON.createObjectNode().put("id", reservationId))
                    .get(5, TimeUnit.SECONDS);
            assertEquals("CHECKED_IN", read.path("data").path("reservationStatus").asText());
        }
    }
}
