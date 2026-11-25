package cse.hms.server.permission;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.employee.EmployeeAPI;
import cse.hms.server.resource.employee.EmployeeRead;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 세션과 역할 판정의 비즈니스 로직. */
class PermissionManager {
    private static final Duration SESSION_LIFETIME = Duration.ofHours(8);
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    private record Session(int employeeId, Instant expiresAt) {}

    ResultRecord<String> login(EmployeeAPI employees, String loginId, String password) {
        if (employees == null || loginId == null || password == null) {
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        ResultRecord<EmployeeRead> employee = employees.login(loginId, password);
        if (!employee.isSuccess()) {
            return new ResultRecord<>(employee.code());
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(employee.object().id(), Instant.now().plus(SESSION_LIFETIME)));
        return new ResultRecord<>(token);
    }

    ResultRecord<Integer> employeeId(String token) {
        if (token == null || token.isBlank()) {
            return new ResultRecord<>(ResultCode.UNAUTHENTICATED);
        }
        Session session = sessions.get(token);
        if (session == null) {
            return new ResultRecord<>(ResultCode.UNAUTHENTICATED);
        }
        if (!Instant.now().isBefore(session.expiresAt())) {
            sessions.remove(token, session);
            return new ResultRecord<>(ResultCode.UNAUTHENTICATED);
        }
        return new ResultRecord<>(session.employeeId());
    }

    /** 명령이 ResourceAPI에서 읽은 직원의 최신 역할을 검사한다. */
    ResultCode check(String token, EmployeeRead employee, Permission required) {
        if (required == null) {
            return ResultCode.INVALID_REQUEST;
        }
        ResultRecord<Integer> session = employeeId(token);
        if (!session.isSuccess() || employee == null || session.object() != employee.id()) {
            return ResultCode.UNAUTHENTICATED;
        }
        if (required == Permission.MANAGER && !employee.isManager()) {
            return ResultCode.FORBIDDEN;
        }
        return ResultCode.SUCCESS;
    }

    ResultCode logout(String token) {
        return token != null && sessions.remove(token) != null
                ? ResultCode.SUCCESS : ResultCode.UNAUTHENTICATED;
    }
}
