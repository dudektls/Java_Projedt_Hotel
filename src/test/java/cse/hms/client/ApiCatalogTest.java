package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiCatalogTest {
    @Test
    void loadsAllBusinessPathsFromTheSpecification() throws Exception {
        // 준비: API 명세서의 업무 경로는 로그인·로그아웃을 제외하고 52개다
        Set<String> representativePaths = Set.of("employee.create", "customer.search.phone",
                "employee.search.lastName", "employee.search.name", "customer.search.name",
                "reservation.checkout", "room.available", "food.order.create",
                "bill.create.checkout", "policy.update", "resource.save",
                "report.occupancy", "report.occupancy.forecast", "report.exception",
                "report.revenue.room", "report.revenue.food");

        // 실행
        List<JsonNode> operations = ApiCatalog.load();
        Set<String> paths = operations.stream()
                .map(operation -> operation.path("path").asText())
                .collect(Collectors.toSet());

        // 검증
        assertEquals(52, operations.size());
        assertEquals(52, paths.size());
        assertTrue(paths.containsAll(representativePaths));
        assertEquals("MANAGER", operations.stream()
                .filter(operation -> operation.path("path").asText().equals("employee.create"))
                .findFirst().orElseThrow().path("role").asText());
        JsonNode reservation = operations.stream()
                .filter(operation -> operation.path("path").asText().equals("reservation.create"))
                .findFirst().orElseThrow();
        assertTrue(reservation.path("template").path("checkIn").isTextual());
        assertTrue(reservation.path("template").path("checkOut").isTextual());
    }
}
