/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.customer;

import cse.hms.server.ResultCode;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 9.
 */
public final class CustomerPackageTestMain {
    private static int passed;
    private static int failed;

    private CustomerPackageTestMain() {}

    public static void main(String[] args) {
        run("고객 생성·조회 및 전화번호 중복",
                CustomerPackageTestMain::createReadAndDuplicatePhone);
        run("고객 수정·삭제 후 전화번호 재사용",
                CustomerPackageTestMain::updateAndDeleteKeepPhoneIndexConsistent);
        run("잘못된 입력과 없는 ID",
                CustomerPackageTestMain::invalidRequestsAndMissingIds);
        run("저장 데이터 복원",
                CustomerPackageTestMain::savedCustomerCanBeRestored);
        run("복원 시 전화번호 중복 거부",
                CustomerPackageTestMain::loadingDuplicatePhoneIsRejected);
        run("복원 시 ID 중복 거부",
                CustomerPackageTestMain::loadingDuplicateIdIsRejected);
        run("복원 후 다음 고객 ID 발급",
                CustomerPackageTestMain::loadedIdAdvances);
        run("saves와 type",
                CustomerPackageTestMain::savesAndType);

        System.out.printf("결과: 통과 %d, 실패 %d%n", passed, failed);
        if (failed != 0) {
            throw new AssertionError(failed + "개 테스트 실패");
        }
    }

    private static void createReadAndDuplicatePhone() {
        CustomerAPI api = new CustomerAPI(10);
        expect(ResultCode.SUCCESS,
                api.create(create("Kim", "010-1111", "Busan", "Mina")));
        expect(new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10),
                api.read(10));
        expect(ResultCode.DUPLICATE,
                api.create(create("Lee", "010-1111", "Seoul", "Jisu")));
        expect(ResultCode.INVALID_REQUEST,
                api.create(create("Lee", null, "Seoul", "Jisu")));
        expect(null, api.read(11));
    }

    private static void updateAndDeleteKeepPhoneIndexConsistent() {
        CustomerAPI api = new CustomerAPI(10);
        expect(ResultCode.SUCCESS,
                api.create(create("Kim", "010-1111", "Busan", "Mina")));
        expect(ResultCode.SUCCESS,
                api.create(create("Lee", "010-2222", "Seoul", "Jisu")));

        expect(ResultCode.DUPLICATE,
                api.update(10, create("Kim", "010-2222", "Busan", "Mina")));
        expect("010-1111", api.read(10).phoneNumber());

        expect(ResultCode.SUCCESS,
                api.update(10, create("Park", "010-3333", "Daegu", "Mina")));
        expect("Park", api.read(10).lastName());

        expect(ResultCode.SUCCESS,
                api.create(create("Choi", "010-1111", "Incheon", "Ara")));
        check(api.read(12) != null,
                "이전 전화번호를 새 고객이 사용할 수 있어야 합니다");

        expect(ResultCode.SUCCESS, api.delete(10));
        expect(null, api.read(10));
        expect(ResultCode.SUCCESS,
                api.create(create("Han", "010-3333", "Daejeon", "Yuna")));
        check(api.read(13) != null,
                "삭제된 고객의 전화번호를 재사용할 수 있어야 합니다");
        expect(ResultCode.NOT_FOUND, api.delete(10));
    }

    private static void invalidRequestsAndMissingIds() {
        CustomerAPI api = new CustomerAPI();
        expect(ResultCode.INVALID_REQUEST, api.create(null));
        expect(ResultCode.INVALID_REQUEST, api.load(null));
        expect(ResultCode.INVALID_REQUEST, api.update(99, null));
        expect(ResultCode.INVALID_REQUEST,
                api.create(create(null, "010-1111", "Busan", "Mina")));
        expect(ResultCode.INVALID_REQUEST,
                api.load(new CustomerRead("Kim", null, "Busan", "Mina", 5)));
        expect(ResultCode.NOT_FOUND,
                api.update(99, create("Kim", "010-1111", "Busan", "Mina")));
        expect(ResultCode.NOT_FOUND, api.delete(99));
        expect(null, api.read(99));
    }

    private static void savedCustomerCanBeRestored() {
        CustomerAPI original = new CustomerAPI(40);
        expect(ResultCode.SUCCESS,
                original.create(create("Kim", "010-1111", "Busan", "Jisu")));
        CustomerRead saved = original.read(40);
        check(original.saves().contains(saved),
                "생성한 고객이 저장 목록에 있어야 합니다");

        CustomerAPI restored = new CustomerAPI(41);
        expect(ResultCode.SUCCESS, restored.load(saved));
        expect(saved, restored.read(40));
        expect(ResultCode.SUCCESS,
                restored.create(create("Lee", "010-2222", "Seoul", "Ara")));
        check(restored.read(41) != null,
                "복원 후 새 고객 ID가 이어져야 합니다");
    }

    private static void loadingDuplicatePhoneIsRejected() {
        CustomerAPI api = new CustomerAPI(20);
        CustomerRead first =
                new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10);
        expect(ResultCode.SUCCESS, api.load(first));
        expect(ResultCode.DUPLICATE, api.load(
                new CustomerRead("Lee", "010-1111", "Seoul", "Jisu", 11)));
        expect(first, api.read(10));
        expect(null, api.read(11));
    }

    private static void loadingDuplicateIdIsRejected() {
        CustomerAPI api = new CustomerAPI(20);
        CustomerRead first =
                new CustomerRead("Kim", "010-1111", "Busan", "Mina", 10);
        expect(ResultCode.SUCCESS, api.load(first));
        expect(ResultCode.DUPLICATE, api.load(
                new CustomerRead("Lee", "010-2222", "Seoul", "Jisu", 10)));
        expect(first, api.read(10));
    }

    private static void loadedIdAdvances() {
        CustomerAPI api = new CustomerAPI();
        expect(ResultCode.SUCCESS, api.load(
                new CustomerRead("Kim", "010-1111", "Busan", "Mina", 7)));
        expect(ResultCode.SUCCESS,
                api.create(create("Lee", "010-2222", "Seoul", "Ara")));
        expect(8, api.read(8).id());
    }

    private static void savesAndType() {
        CustomerAPI api = new CustomerAPI(3);
        expect(CustomerRead.class, api.type());
        check(api.saves().isEmpty(), "처음 저장 목록은 비어 있어야 합니다");

        expect(ResultCode.SUCCESS,
                api.create(create("Kim", "010-1111", "Busan", "Mina")));
        CustomerRead created = api.read(3);
        List<CustomerRead> saved = api.saves();
        expect(1, saved.size());
        check(saved.contains(created),
                "생성한 고객이 저장 목록에 있어야 합니다");

        expect(ResultCode.SUCCESS,
                api.update(3, create("Park", "010-3333", "Daegu", "Mina")));
        check(api.saves().contains(api.read(3)),
                "수정한 고객이 저장 목록에 반영되어야 합니다");

        expect(ResultCode.SUCCESS, api.delete(3));
        check(api.saves().isEmpty(),
                "삭제한 고객은 저장 목록에서 빠져야 합니다");
    }

    private static CustomerCreateRecord create(
            String lastName, String phoneNumber, String address, String name) {
        return new CustomerCreateRecord(lastName, phoneNumber, address, name);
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
