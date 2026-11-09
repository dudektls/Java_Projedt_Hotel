/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.employee;

import cse.hms.server.ResultCode;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
public final class EmployeePackageTestMain {
    private static int passed;
    private static int failed;

    private EmployeePackageTestMain() {}

    public static void main(String[] args) {
        run("직원 생성·조회 및 로그인",
                EmployeePackageTestMain::createReadAndLogin);
        run("직원 수정·삭제 후 로그인 ID 재사용",
                EmployeePackageTestMain::updateAndDeleteKeepLoginIndexConsistent);
        run("잘못된 입력과 없는 ID",
                EmployeePackageTestMain::invalidRequestsAndMissingIds);
        run("저장 데이터 복원 및 인증",
                EmployeePackageTestMain::savedEmployeeCanBeRestored);
        run("복원 시 로그인 ID 중복 거부",
                EmployeePackageTestMain::loadingDuplicateLoginIsRejected);
        run("복원 시 ID 중복 거부",
                EmployeePackageTestMain::loadingDuplicateIdIsRejected);
        run("복원 후 다음 직원 ID 발급",
                EmployeePackageTestMain::loadedIdAdvances);
        run("saves와 type",
                EmployeePackageTestMain::savesAndType);

        System.out.printf("결과: 통과 %d, 실패 %d%n", passed, failed);
        if (failed != 0) {
            throw new AssertionError(failed + "개 테스트 실패");
        }
    }

    private static void createReadAndLogin() {
        EmployeeAPI api = new EmployeeAPI(20);
        expect(ResultCode.SUCCESS,
                api.create(create("secret", "staff", "Mina", false)));
        expect(new EmployeeRead("staff", "Mina", false, 20), api.read(20));

        EmployeeSaveRecord saved = savedEmployee(api, 20);
        check(!Objects.equals("secret", saved.password()),
                "저장 데이터에 평문 비밀번호가 들어가면 안 됩니다");
        check(saved.password().matches("[0-9a-f]{64}"),
                "저장 비밀번호는 SHA-256의 64자리 16진수여야 합니다");

        expect(ResultCode.DUPLICATE,
                api.create(create("other", "staff", "Jisu", true)));
        expect(ResultCode.SUCCESS, api.login("staff", "secret"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login("staff", "wrong"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login("missing", "secret"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login("staff", null));
    }

    private static void updateAndDeleteKeepLoginIndexConsistent() {
        EmployeeAPI api = new EmployeeAPI(30);
        expect(ResultCode.SUCCESS,
                api.create(create("old-pass", "alice", "Alice", false)));
        expect(ResultCode.SUCCESS,
                api.create(create("bob-pass", "bob", "Bob", false)));

        expect(ResultCode.DUPLICATE,
                api.update(30, create("new-pass", "bob", "Alice", true)));
        expect(ResultCode.SUCCESS, api.login("alice", "old-pass"));

        expect(ResultCode.SUCCESS,
                api.update(30, create(
                        "new-pass", "alice-new", "Alice New", true)));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login("alice", "old-pass"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login("alice-new", "old-pass"));
        expect(ResultCode.SUCCESS, api.login("alice-new", "new-pass"));
        expect(new EmployeeRead("alice-new", "Alice New", true, 30),
                api.read(30));

        expect(ResultCode.SUCCESS, api.delete(30));
        expect(null, api.read(30));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login("alice-new", "new-pass"));

        expect(ResultCode.SUCCESS,
                api.create(create(
                        "third-pass", "alice-new", "Carol", false)));
        check(api.read(32) != null,
                "삭제된 로그인 ID를 새 직원이 사용할 수 있어야 합니다");
    }

    private static void invalidRequestsAndMissingIds() {
        EmployeeAPI api = new EmployeeAPI();
        expect(ResultCode.INVALID_REQUEST, api.create(null));
        expect(ResultCode.INVALID_REQUEST, api.load(null));
        expect(ResultCode.INVALID_REQUEST, api.update(99, null));
        expect(ResultCode.INVALID_REQUEST,
                api.create(create(null, "staff", "Mina", false)));
        expect(ResultCode.INVALID_REQUEST,
                api.load(new EmployeeSaveRecord(
                        null, "staff", "Mina", false, 6)));
        expect(ResultCode.NOT_FOUND,
                api.update(99, create("secret", "staff", "Mina", false)));
        expect(ResultCode.NOT_FOUND, api.delete(99));
        expect(null, api.read(99));
        expect(ResultCode.AUTHENTICATION_FAILED,
                api.login(null, "secret"));
    }

    private static void savedEmployeeCanBeRestored() {
        EmployeeAPI original = new EmployeeAPI(40);
        expect(ResultCode.SUCCESS,
                original.create(create("secret", "staff", "Mina", true)));
        EmployeeSaveRecord saved = savedEmployee(original, 40);

        EmployeeAPI restored = new EmployeeAPI(41);
        expect(ResultCode.SUCCESS, restored.load(saved));
        expect(original.read(40), restored.read(40));
        expect(saved, savedEmployee(restored, 40));
        expect(ResultCode.SUCCESS, restored.login("staff", "secret"));
    }

    private static void loadingDuplicateLoginIsRejected() {
        EmployeeAPI source = new EmployeeAPI(10);
        expect(ResultCode.SUCCESS,
                source.create(create(
                        "first-pass", "staff", "Mina", false)));
        EmployeeSaveRecord saved = savedEmployee(source, 10);

        EmployeeAPI api = new EmployeeAPI(20);
        expect(ResultCode.SUCCESS, api.load(saved));
        expect(ResultCode.DUPLICATE, api.load(
                new EmployeeSaveRecord(
                        saved.password(), "staff", "Jisu", true, 11)));
        expect(ResultCode.SUCCESS, api.login("staff", "first-pass"));
        expect(null, api.read(11));
    }

    private static void loadingDuplicateIdIsRejected() {
        EmployeeAPI source = new EmployeeAPI(10);
        expect(ResultCode.SUCCESS,
                source.create(create("secret", "staff", "Mina", false)));
        EmployeeSaveRecord saved = savedEmployee(source, 10);

        EmployeeAPI api = new EmployeeAPI();
        expect(ResultCode.SUCCESS, api.load(saved));
        expect(ResultCode.DUPLICATE, api.load(
                new EmployeeSaveRecord(
                        saved.password(), "other", "Jisu", true, 10)));
        expect(new EmployeeRead("staff", "Mina", false, 10), api.read(10));
    }

    private static void loadedIdAdvances() {
        EmployeeAPI source = new EmployeeAPI(7);
        expect(ResultCode.SUCCESS,
                source.create(create("secret", "staff", "Mina", false)));
        EmployeeSaveRecord saved = savedEmployee(source, 7);

        EmployeeAPI api = new EmployeeAPI();
        expect(ResultCode.SUCCESS, api.load(saved));
        expect(ResultCode.SUCCESS,
                api.create(create("other", "manager", "Ara", true)));
        expect(8, api.read(8).id());
    }

    private static void savesAndType() {
        EmployeeAPI api = new EmployeeAPI(3);
        expect(EmployeeSaveRecord.class, api.type());
        check(api.saves().isEmpty(), "처음 저장 목록은 비어 있어야 합니다");

        expect(ResultCode.SUCCESS,
                api.create(create("secret", "staff", "Mina", false)));
        List<EmployeeSaveRecord> saved = api.saves();
        expect(1, saved.size());
        check(saved.contains(savedEmployee(api, 3)),
                "생성한 직원이 저장 목록에 있어야 합니다");

        expect(ResultCode.SUCCESS,
                api.update(3, create("new-pass", "staff", "Mina", true)));
        EmployeeSaveRecord updated = savedEmployee(api, 3);
        expect(true, updated.role());
        check(!Objects.equals(saved.get(0).password(), updated.password()),
                "수정한 비밀번호가 저장 목록에 반영되어야 합니다");

        expect(ResultCode.SUCCESS, api.delete(3));
        check(api.saves().isEmpty(),
                "삭제한 직원은 저장 목록에서 빠져야 합니다");
    }

    private static EmployeeCreateRecord create(
            String password, String loginId, String name, boolean role) {
        return new EmployeeCreateRecord(password, loginId, name, role);
    }

    private static EmployeeSaveRecord savedEmployee(EmployeeAPI api, int id) {
        for (EmployeeSaveRecord record : api.saves()) {
            if (record.id() == id) {
                return record;
            }
        }
        throw new AssertionError("저장 목록에 직원 ID " + id + "가 없습니다");
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (Throwable error) {
            failed++;
            System.out.println("FAIL " + name + " : " + error);
        }
    }

    private static void expect(Object expected, Object actual) {
        check(Objects.equals(expected, actual),
                "기대=" + expected + ", 실제=" + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
