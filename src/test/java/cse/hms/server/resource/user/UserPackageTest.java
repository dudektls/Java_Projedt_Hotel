/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 6.
 */

import cse.hms.server.ResultCode;
import java.util.Objects;

public final class UserPackageTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        run("고객 생성·조회 및 전화번호 중복",
                UserPackageTest::customerCreateReadAndDuplicatePhone);
        run("고객 수정·삭제 후 전화번호 재사용",
                UserPackageTest::customerUpdateAndDeleteKeepPhoneIndexConsistent);
        run("직원 생성·조회 및 로그인",
                UserPackageTest::employeeCreateReadAndLogin);
        run("직원 수정·삭제 후 로그인 ID 재사용",
                UserPackageTest::employeeUpdateAndDeleteKeepLoginIndexConsistent);
        run("잘못된 입력과 없는 ID",
                UserPackageTest::invalidRequestsAndMissingIds);
        run("저장 데이터 복원 및 인증",
                UserPackageTest::loadedUsersKeepDataAndStoredPasswordWorks);
        run("복원 시 고객 전화번호 중복 거부",
                UserPackageTest::loadingDuplicateCustomerPhoneIsRejected);
        run("복원 시 고객 ID 중복 거부",
                UserPackageTest::loadingDuplicateCustomerIdIsRejected);
        run("복원 시 직원 로그인 ID 중복 거부",
                UserPackageTest::loadingDuplicateEmployeeLoginIsRejected);
        run("고객·직원 간 동일 ID 복원 거부",
                UserPackageTest::loadingCrossTypeDuplicateIdIsRejected);
        run("복원 후 공통 ID 이어서 발급",
                UserPackageTest::loadedIdAdvancesForBothTypes);

        System.out.printf("결과: 통과 %d, 실패 %d%n", passed, failed);
        if (failed != 0) {
            throw new AssertionError(failed + "개 테스트 실패");
        }
    }

    private static void customerCreateReadAndDuplicatePhone() {
        UserAPI users = new UserAPI(10);

        expect(ResultCode.SUCCESS,
                users.create("Kim", "010-1111", "Busan", "Mina"));
        expect(new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10),
                users.readCustomer(10));
        expect(ResultCode.DUPLICATE,
                users.create("Lee", "010-1111", "Seoul", "Jisu"));
        expect(ResultCode.INVALID_REQUEST,
                users.create("Lee", null, "Seoul", "Jisu"));
        expect(null, users.readCustomer(11));
    }

    private static void customerUpdateAndDeleteKeepPhoneIndexConsistent() {
        UserAPI users = new UserAPI(10);

        expect(ResultCode.SUCCESS,
                users.create("Kim", "010-1111", "Busan", "Mina"));
        expect(ResultCode.SUCCESS,
                users.create("Lee", "010-2222", "Seoul", "Jisu"));

        expect(ResultCode.DUPLICATE,
                users.update("Kim", "010-2222", "Busan", "Mina", 10));
        expect("010-1111", users.readCustomer(10).phoneNumber());

        expect(ResultCode.SUCCESS,
                users.update("Park", "010-3333", "Daegu", "Mina", 10));
        expect("Park", users.readCustomer(10).lastName());

        expect(ResultCode.SUCCESS,
                users.create("Choi", "010-1111", "Incheon", "Ara"));
        check(users.readCustomer(12) != null,
                "이전 전화번호를 새 고객이 사용할 수 있어야 합니다");

        expect(ResultCode.SUCCESS, users.delete(10));
        expect(null, users.readCustomer(10));

        expect(ResultCode.SUCCESS,
                users.create("Han", "010-3333", "Daejeon", "Yuna"));
        check(users.readCustomer(13) != null,
                "삭제된 고객의 전화번호를 재사용할 수 있어야 합니다");
        expect(ResultCode.NOT_FOUND, users.delete(10));
    }

    private static void employeeCreateReadAndLogin() {
        UserAPI users = new UserAPI(20);

        expect(ResultCode.SUCCESS,
                users.create("secret", "staff", "Mina", false));

        EmployeeRead employee = users.readEmployee(20);
        check(employee != null, "생성한 직원을 조회할 수 있어야 합니다");
        expect("staff", employee.loginId());
        expect("Mina", employee.name());
        expect(false, employee.role());
        check(!Objects.equals("secret", employee.password()),
                "평문 비밀번호가 저장되면 안 됩니다");

        expect(ResultCode.DUPLICATE,
                users.create("other", "staff", "Jisu", true));
        expect(ResultCode.SUCCESS, users.login("staff", "secret"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                users.login("staff", "wrong"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                users.login("missing", "secret"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                users.login("staff", null));
    }

    private static void employeeUpdateAndDeleteKeepLoginIndexConsistent() {
        UserAPI users = new UserAPI(30);

        expect(ResultCode.SUCCESS,
                users.create("old-pass", "alice", "Alice", false));
        expect(ResultCode.SUCCESS,
                users.create("bob-pass", "bob", "Bob", false));

        expect(ResultCode.DUPLICATE,
                users.update("new-pass", "bob", "Alice", 30, true));
        expect(ResultCode.SUCCESS, users.login("alice", "old-pass"));

        expect(ResultCode.SUCCESS,
                users.update("new-pass", "alice-new", "Alice New", 30, true));
        expect(ResultCode.AUTHENTICATION_FAILED,
                users.login("alice", "old-pass"));
        expect(ResultCode.AUTHENTICATION_FAILED,
                users.login("alice-new", "old-pass"));
        expect(ResultCode.SUCCESS, users.login("alice-new", "new-pass"));

        expect("Alice New", users.readEmployee(30).name());
        expect(true, users.readEmployee(30).role());

        expect(ResultCode.SUCCESS, users.delete(30));
        expect(null, users.readEmployee(30));
        expect(ResultCode.AUTHENTICATION_FAILED,
                users.login("alice-new", "new-pass"));

        expect(ResultCode.SUCCESS,
                users.create("third-pass", "alice-new", "Carol", false));
        check(users.readEmployee(32) != null,
                "삭제된 로그인 ID를 새 직원이 사용할 수 있어야 합니다");
    }

    private static void invalidRequestsAndMissingIds() {
        UserAPI users = new UserAPI();

        expect(ResultCode.INVALID_REQUEST,
                users.create(null, "010-1111", "Busan", "Mina"));
        expect(ResultCode.INVALID_REQUEST,
                users.create(null, "staff", "Mina", false));
        expect(ResultCode.INVALID_REQUEST,
                users.load("Kim", null, "Busan", "Mina", 5));
        expect(ResultCode.INVALID_REQUEST,
                users.load(null, "staff", "Mina", 6, false));

        expect(ResultCode.NOT_FOUND,
                users.update("Kim", "010-1111", "Busan", "Mina", 99));
        expect(ResultCode.NOT_FOUND,
                users.update("secret", "staff", "Mina", 99, false));
        expect(ResultCode.NOT_FOUND, users.delete(99));
        expect(null, users.readCustomer(99));
        expect(null, users.readEmployee(99));
    }

    private static void loadedUsersKeepDataAndStoredPasswordWorks() {
        UserAPI original = new UserAPI(40);

        expect(ResultCode.SUCCESS,
                original.create("secret", "staff", "Mina", true));
        expect(ResultCode.SUCCESS,
                original.create("Kim", "010-1111", "Busan", "Jisu"));

        EmployeeRead savedEmployee = original.readEmployee(40);
        CustomerRead savedCustomer = original.readCustomer(41);

        UserAPI restored = new UserAPI(42);
        expect(ResultCode.SUCCESS,
                restored.load(savedEmployee.password(),
                        savedEmployee.loginId(), savedEmployee.name(),
                        savedEmployee.id(), savedEmployee.role()));
        expect(ResultCode.SUCCESS,
                restored.load(savedCustomer.lastName(),
                        savedCustomer.phoneNumber(), savedCustomer.address(),
                        savedCustomer.name(), savedCustomer.id()));

        expect(savedEmployee, restored.readEmployee(40));
        expect(savedCustomer, restored.readCustomer(41));
        expect(ResultCode.SUCCESS, restored.login("staff", "secret"));

        expect(ResultCode.SUCCESS,
                restored.create("Lee", "010-2222", "Seoul", "Ara"));
        check(restored.readCustomer(42) != null,
                "복원 후 새 고객 ID가 이어져야 합니다");
    }

    private static void loadingDuplicateCustomerPhoneIsRejected() {
        UserAPI users = new UserAPI(20);

        expect(ResultCode.SUCCESS,
                users.load("Kim", "010-1111", "Busan", "Mina", 10));
        expect(ResultCode.DUPLICATE,
                users.load("Lee", "010-1111", "Seoul", "Jisu", 11));
        expect(new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10),
                users.readCustomer(10));
        expect(null, users.readCustomer(11));
    }

    private static void loadingDuplicateCustomerIdIsRejected() {
        UserAPI users = new UserAPI(20);

        expect(ResultCode.SUCCESS,
                users.load("Kim", "010-1111", "Busan", "Mina", 10));
        expect(ResultCode.DUPLICATE,
                users.load("Lee", "010-2222", "Seoul", "Jisu", 10));
        expect(new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10),
                users.readCustomer(10));
    }

    private static void loadingDuplicateEmployeeLoginIsRejected() {
        UserAPI source = new UserAPI(10);

        expect(ResultCode.SUCCESS,
                source.create("first-pass", "staff", "Mina", false));
        String hash = source.readEmployee(10).password();

        UserAPI users = new UserAPI(20);
        expect(ResultCode.SUCCESS,
                users.load(hash, "staff", "Mina", 10, false));
        expect(ResultCode.DUPLICATE,
                users.load(hash, "staff", "Jisu", 11, true));
        expect(ResultCode.SUCCESS,
                users.login("staff", "first-pass"));
        expect(null, users.readEmployee(11));
    }

    private static void loadingCrossTypeDuplicateIdIsRejected() {
        UserAPI source = new UserAPI(30);
        expect(ResultCode.SUCCESS,
                source.create("secret", "staff", "Mina", false));
        String hash = source.readEmployee(30).password();

        UserAPI customerFirst = new UserAPI();
        expect(ResultCode.SUCCESS,
                customerFirst.load("Kim", "010-1111", "Busan", "Jisu", 7));
        expect(ResultCode.DUPLICATE,
                customerFirst.load(hash, "staff", "Mina", 7, false));
        check(customerFirst.readCustomer(7) != null,
                "고객 ID 7은 유지되어야 합니다");
        expect(null, customerFirst.readEmployee(7));
        expect(ResultCode.SUCCESS, customerFirst.delete(7));
        expect(ResultCode.NOT_FOUND, customerFirst.delete(7));

        UserAPI employeeFirst = new UserAPI();
        expect(ResultCode.SUCCESS,
                employeeFirst.load(hash, "staff", "Mina", 7, false));
        expect(ResultCode.DUPLICATE,
                employeeFirst.load("Kim", "010-1111", "Busan", "Jisu", 7));
        check(employeeFirst.readEmployee(7) != null,
                "직원 ID 7은 유지되어야 합니다");
        expect(null, employeeFirst.readCustomer(7));
        expect(ResultCode.SUCCESS,
                employeeFirst.login("staff", "secret"));
        expect(ResultCode.SUCCESS, employeeFirst.delete(7));
        expect(ResultCode.NOT_FOUND, employeeFirst.delete(7));
    }

    private static void loadedIdAdvancesForBothTypes() {
        UserAPI users = new UserAPI();

        expect(ResultCode.SUCCESS,
                users.load("Kim", "010-1111", "Busan", "Mina", 7));
        expect(ResultCode.SUCCESS,
                users.create("secret", "staff", "Jisu", false));
        check(users.readEmployee(8) != null,
                "고객 ID 7 다음에는 직원 ID 8을 발급해야 합니다");

        expect(ResultCode.SUCCESS,
                users.create("Lee", "010-2222", "Seoul", "Ara"));
        check(users.readCustomer(9) != null,
                "직원 ID 8 다음에는 고객 ID 9를 발급해야 합니다");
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