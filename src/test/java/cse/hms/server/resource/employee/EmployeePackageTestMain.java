/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.employee;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
class EmployeePackageTest {

    @Test
    void createReadAndAuthenticate() {
        EmployeeAPI api = new EmployeeAPI(20);
        assertEquals(ResultCode.SUCCESS, api.create(employee("secret", "staff", "Kim", "Mina", false)));
        EmployeeRead expected = new EmployeeRead("staff", "Kim", "Mina", false, 20);

        assertEquals(expected, success(api.read(20)));
        assertEquals(expected, success(api.login("staff", "secret")));
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("staff", "wrong").code());
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("missing", "secret").code());
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("staff", null).code());
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login(null, "secret").code());
        assertEquals(ResultCode.DUPLICATE,
                api.create(employee("other", "staff", "Lee", "Jisu", true)));

        EmployeeSaveRecord saved = savedEmployee(api, 20);
        assertNotEquals("secret", saved.password());
        assertTrue(saved.password().startsWith("pbkdf2-sha256-hmac$600000$"));
        assertEquals(expected.loginId(), saved.loginId());
        assertEquals(ResultCode.SUCCESS, api.create(employee("secret", "staff2", "Lee", "Jisu", false)));
        assertNotEquals(saved.password(), savedEmployee(api, 21).password());
    }

    @Test
    void updateChangesCredentialsAndReleasesOldLoginId() {
        EmployeeAPI api = new EmployeeAPI(30);
        assertEquals(ResultCode.SUCCESS, api.create(employee("old-pass", "alice", "Kim", "Alice", false)));
        assertEquals(ResultCode.SUCCESS, api.create(employee("bob-pass", "bob", "Lee", "Bob", false)));

        assertEquals(ResultCode.DUPLICATE,
                api.update(30, employee("new-pass", "bob", "Park", "Alice", true)));
        assertEquals(ResultCode.SUCCESS, api.login("alice", "old-pass").code());

        assertEquals(ResultCode.SUCCESS,
                api.update(30, employee("new-pass", "alice-new", "Park", "Alice", true)));
        EmployeeRead updated = new EmployeeRead("alice-new", "Park", "Alice", true, 30);
        assertEquals(updated, success(api.read(30)));
        assertEquals(updated, success(api.login("alice-new", "new-pass")));
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("alice", "old-pass").code());
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("alice-new", "old-pass").code());
        assertEquals(ResultCode.SUCCESS,
                api.create(employee("other", "alice", "Choi", "Carol", false)));
        assertEquals(32, success(api.read(32)).id());
    }

    @Test
    void managerSearchTracksUpdatedAndDeletedLastNames() {
        EmployeeManager manager = new EmployeeManager(1);
        assertEquals(ResultCode.SUCCESS,
                manager.createEmployee("secret", "staff", "Kim", "Mina", false));
        assertEquals(List.of(new EmployeeRead("staff", "Kim", "Mina", false, 1)),
                success(manager.searchLastName("Kim")));

        assertEquals(ResultCode.SUCCESS,
                manager.updateEmployee("new-pass", "staff", "Lee", "Mina", 1, true));
        assertNull(manager.searchLastName("Kim"));
        assertEquals(List.of(new EmployeeRead("staff", "Lee", "Mina", true, 1)),
                success(manager.searchLastName("Lee")));
        assertEquals(ResultCode.SUCCESS, manager.deleteEmployee(1));
        assertNull(manager.searchLastName("Lee"));
    }

    @Test
    void deleteClearsLoginAndAllowsReuse() {
        EmployeeAPI api = new EmployeeAPI(3);
        assertEquals(ResultCode.SUCCESS, api.create(employee("secret", "staff", "Kim", "Mina", false)));

        assertEquals(ResultCode.SUCCESS, api.delete(3));
        assertEquals(ResultCode.NOT_FOUND, api.read(3).code());
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("staff", "secret").code());
        assertEquals(ResultCode.NOT_FOUND, api.delete(3));
        assertEquals(ResultCode.SUCCESS, api.create(employee("other", "staff", "Lee", "Jisu", true)));
        assertEquals(4, success(api.read(4)).id());
    }

    @Test
    void saveLoadPreservesPasswordHashAndAdvancesId() {
        byte[] passwordKey = new byte[32];
        new SecureRandom().nextBytes(passwordKey);
        EmployeeAPI original = new EmployeeAPI(passwordKey, 40);
        assertEquals(ResultCode.SUCCESS, original.create(employee("secret", "staff", "Kim", "Mina", true)));
        EmployeeSaveRecord saved = savedEmployee(original, 40);
        assertEquals(EmployeeSaveRecord.class, original.type());
        assertEquals(List.of(saved), success(original.saves()));

        EmployeeAPI restored = new EmployeeAPI(passwordKey);
        assertEquals(ResultCode.SUCCESS, restored.load(saved));
        assertEquals(saved, savedEmployee(restored, 40));
        assertEquals(success(original.read(40)), success(restored.read(40)));
        assertEquals(success(original.login("staff", "secret")),
                success(restored.login("staff", "secret")));
        assertEquals(ResultCode.DUPLICATE,
                restored.load(new EmployeeSaveRecord(saved.password(), "other", "Lee", "Jisu", false, 40)));
        assertEquals(ResultCode.DUPLICATE,
                restored.load(new EmployeeSaveRecord(saved.password(), "staff", "Lee", "Jisu", false, 41)));
        assertEquals(ResultCode.SUCCESS,
                restored.create(employee("other", "manager", "Lee", "Jisu", false)));
        assertEquals(41, success(restored.read(41)).id());

        EmployeeAPI wrongKey = new EmployeeAPI(new byte[32]);
        assertEquals(ResultCode.SUCCESS, wrongKey.load(saved));
        assertEquals(ResultCode.AUTHENTICATION_FAILED, wrongKey.login("staff", "secret").code());
    }

    @Test
    void legacyPasswordIsUpgradedAfterLogin() throws Exception {
        EmployeeAPI api = new EmployeeAPI();
        byte[] hash = MessageDigest.getInstance("SHA-256").digest("secret".getBytes(StandardCharsets.UTF_8));
        String legacyPassword = java.util.HexFormat.of().formatHex(hash);
        EmployeeSaveRecord saved = new EmployeeSaveRecord(legacyPassword, "staff", "Kim", "Mina", false, 7);

        assertEquals(ResultCode.SUCCESS, api.load(saved));
        assertEquals(ResultCode.AUTHENTICATION_FAILED, api.login("staff", "wrong").code());
        assertEquals(ResultCode.SUCCESS, api.login("staff", "secret").code());
        assertTrue(savedEmployee(api, 7).password().startsWith("pbkdf2-sha256-hmac$600000$"));
        assertEquals(ResultCode.SUCCESS, api.login("staff", "secret").code());
    }

    @Test
    void invalidInputAndUnknownIdsReturnCodes() {
        EmployeeAPI api = new EmployeeAPI();
        assertEquals(ResultCode.INVALID_REQUEST, api.create(null));
        assertEquals(ResultCode.INVALID_REQUEST, api.load(null));
        assertEquals(ResultCode.INVALID_REQUEST, api.update(99, null));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(employee(null, "staff", "Kim", "Mina", false)));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(employee("secret", null, "Kim", "Mina", false)));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.create(employee(" ", "staff", "Kim", "Mina", false)));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.load(new EmployeeSaveRecord(null, "staff", "Kim", "Mina", false, 7)));
        assertEquals(ResultCode.INVALID_REQUEST,
                api.load(new EmployeeSaveRecord("wrong", "staff", "Kim", "Mina", false, 7)));
        assertEquals(ResultCode.NOT_FOUND,
                api.update(99, employee("secret", "staff", "Kim", "Mina", false)));
        assertEquals(ResultCode.NOT_FOUND, api.read(99).code());
        assertNull(api.read(99).object());
        assertEquals(ResultCode.NOT_FOUND, api.delete(99));
        assertTrue(success(api.saves()).isEmpty());
    }

    private static EmployeeCreateRecord employee(
            String password, String loginId, String lastName, String name, boolean manager) {
        return new EmployeeCreateRecord(password, loginId, lastName, name, manager);
    }

    private static EmployeeSaveRecord savedEmployee(EmployeeAPI api, int id) {
        return success(api.saves()).stream()
                .filter(record -> record.id() == id)
                .findFirst()
                .orElseThrow(() -> new AssertionError("저장 목록에 직원 ID " + id + "가 없습니다"));
    }

    private static <T> T success(ResultRecord<T> result) {
        assertEquals(ResultCode.SUCCESS, result.code());
        return result.object();
    }
}
