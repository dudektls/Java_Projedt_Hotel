/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.reservation;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 6.
 */

import cse.hms.server.ResultCode;
import cse.hms.server.resource.ReservationInterface;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public final class ReservationTestMain {
    private static final LocalDateTime CREATED =
            LocalDateTime.of(2020, 1, 1, 9, 0);
    private static final LocalDateTime IN =
            LocalDateTime.of(2030, 1, 10, 15, 0);
    private static final LocalDateTime OUT =
            LocalDateTime.of(2030, 1, 12, 11, 0);

    private static final BigDecimal PRICE_100 =
            new BigDecimal("100000");
    private static final BigDecimal PRICE_120 =
            new BigDecimal("120000");
    private static final BigDecimal PRICE_150 =
            new BigDecimal("150000");

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        run("빈 목록에서 첫 예약 생성",
                ReservationTestMain::createOnEmptySchedule);
        run("겹치지 않는 예약 생성",
                ReservationTestMain::createNonOverlapping);
        run("겹치는 같은 객실 예약 거부",
                ReservationTestMain::rejectOverlappingCreate);
        run("수정으로 생기는 객실 충돌 거부",
                ReservationTestMain::rejectOverlappingUpdate);
        run("충돌 판정의 시간·객실 경계",
                ReservationTestMain::conflictPredicate);
        run("불완전한 입력 거부",
                ReservationTestMain::rejectNullInput);
        run("저장·조회·삭제와 인터페이스 전달",
                ReservationTestMain::loadReadDelete);
        run("중복 ID 및 없는 ID 처리",
                ReservationTestMain::duplicateAndMissingIds);
        run("수정 시 생성 시각 보존",
                ReservationTestMain::updatePreservesCreatedAt);
        run("체크아웃 상태 이름",
                ReservationTestMain::checkoutStatusName);
        run("불러온 예약 다음 ID로 생성",
                ReservationTestMain::loadAdvancesNextId);
        run("가격·인원·날짜 범위 검사",
                ReservationTestMain::rejectInvalidRanges);

        System.out.printf("결과: 통과 %d, 실패 %d%n", passed, failed);
        if (failed != 0) {
            throw new AssertionError(failed + "개 테스트 실패");
        }
    }

    private static void createOnEmptySchedule() {
        ReservationAPI api = new ReservationAPI(40);

        expect(ResultCode.SUCCESS, api.create(
                1, 2, 101, 2, PRICE_120,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        ReservationRead read = api.read(40);
        check(read != null, "생성된 ID 40을 조회할 수 있어야 합니다");
        expect(101, read.roomId());
    }

    private static void createNonOverlapping() {
        ReservationAPI api = new ReservationAPI();
        seed(api, 7, 101, ReservationStatus.RESERVED, IN, OUT);

        expect(ResultCode.SUCCESS, api.create(
                2, 3, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                OUT, OUT.plusDays(1)));

        check(api.read(8) != null,
                "기존 예약의 퇴실 시각부터 새 예약이 가능해야 합니다");
    }

    private static void rejectOverlappingCreate() {
        ReservationAPI api = new ReservationAPI();
        seed(api, 7, 101, ReservationStatus.RESERVED, IN, OUT);

        expect(ResultCode.CONFLICT, api.create(
                2, 3, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN.plusHours(1), OUT.plusHours(1)));

        check(api.read(8) == null,
                "거부된 예약은 저장되면 안 됩니다");
    }

    private static void rejectOverlappingUpdate() {
        ReservationAPI api = new ReservationAPI();
        seed(api, 7, 101, ReservationStatus.RESERVED, IN, OUT);
        seed(api, 8, 202, ReservationStatus.RESERVED, IN, OUT);

        expect(ResultCode.CONFLICT, api.update(
                8, 2, 3, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        expect(202, api.read(8).roomId());
    }

    private static void conflictPredicate() {
        ReservationHashMap map = new ReservationHashMap();
        map.putReservation(
                7, reservation(7, 101, ReservationStatus.RESERVED,
                        IN, OUT));

        check(map.isCrashedReservation(reservation(
                8, 101, ReservationStatus.RESERVED,
                IN.plusHours(1), OUT.plusHours(1))),
                "같은 객실의 겹치는 시간은 충돌");

        check(!map.isCrashedReservation(reservation(
                8, 101, ReservationStatus.RESERVED,
                OUT, OUT.plusDays(1))),
                "경계가 맞닿은 시간은 비충돌");

        check(!map.isCrashedReservation(reservation(
                8, 202, ReservationStatus.RESERVED,
                IN, OUT)),
                "다른 객실은 비충돌");

        check(!map.isCrashedReservation(reservation(
                7, 101, ReservationStatus.RESERVED,
                IN, OUT)),
                "자기 자신의 ID는 제외");

        ReservationHashMap canceledMap = new ReservationHashMap();
        canceledMap.putReservation(
                7, reservation(7, 101, ReservationStatus.CANCELED,
                        IN, OUT));

        check(!canceledMap.isCrashedReservation(reservation(
                8, 101, ReservationStatus.RESERVED,
                IN, OUT)),
                "취소된 예약은 충돌하지 않음");
    }

    private static void rejectNullInput() {
        ReservationAPI api = new ReservationAPI();

        expect(ResultCode.INVALID_REQUEST, api.create(
                1, 2, 101, 2, PRICE_100,
                null, PaymentStatus.UNPAID, IN, OUT));

        expect(ResultCode.INVALID_REQUEST, api.load(
                7, 1, 2, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, null,
                CREATED, CREATED, IN, OUT));

        expect(ResultCode.INVALID_REQUEST, api.create(
                1, 2, 101, 2, null,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        expect(ResultCode.INVALID_REQUEST, api.load(
                7, 1, 2, 101, 2, null,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                CREATED, CREATED, IN, OUT));

        check(api.read(7) == null,
                "잘못된 입력은 저장되면 안 됩니다");
    }

    private static void loadAdvancesNextId() {
        ReservationAPI api = new ReservationAPI();
        seed(api, 0, 101, ReservationStatus.RESERVED, IN, OUT);

        expect(ResultCode.SUCCESS, api.create(
                2, 3, 202, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        expect(101, api.read(0).roomId());
        expect(202, api.read(1).roomId());
    }

    private static void rejectInvalidRanges() {
        ReservationAPI api = new ReservationAPI();

        expect(ResultCode.INVALID_RANGE, api.create(
                1, 2, 101, 2, new BigDecimal("-1"),
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        expect(ResultCode.INVALID_RANGE, api.create(
                1, 2, 101, 0, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        expect(ResultCode.INVALID_RANGE, api.create(
                1, 2, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                OUT, IN));

        expect(ResultCode.INVALID_RANGE, api.load(
                7, 1, 2, 101, 0, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                CREATED, CREATED, IN, OUT));

        check(api.read(0) == null && api.read(7) == null,
                "범위가 잘못된 예약은 저장되면 안 됩니다");
    }

    private static void loadReadDelete() {
        ReservationInterface resource =
                new ReservationInterface(new ReservationAPI());

        ReservationRead value = new ReservationRead(
                7, 1, 2, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                CREATED, CREATED, IN, OUT);

        expect(ResultCode.SUCCESS, resource.load(value));
        expect(value, resource.read(7));
        expect(ResultCode.SUCCESS, resource.delete(7));
        check(resource.read(7) == null,
                "삭제 후 조회 결과는 null이어야 합니다");
    }

    private static void duplicateAndMissingIds() {
        ReservationAPI api = new ReservationAPI();
        seed(api, 7, 101, ReservationStatus.RESERVED, IN, OUT);

        expect(ResultCode.DUPLICATE, api.load(
                7, 1, 2, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                CREATED, CREATED, IN, OUT));

        expect(ResultCode.NOT_FOUND, api.update(
                99, 1, 2, 101, 2, PRICE_100,
                ReservationStatus.RESERVED, PaymentStatus.UNPAID,
                IN, OUT));

        expect(ResultCode.NOT_FOUND, api.delete(99));
        check(api.read(99) == null,
                "없는 ID 조회 결과는 null이어야 합니다");
    }

    private static void updatePreservesCreatedAt() {
        ReservationAPI api = new ReservationAPI();
        seed(api, 7, 101, ReservationStatus.RESERVED, IN, OUT);

        expect(ResultCode.SUCCESS, api.update(
                7, 3, 4, 102, 3, PRICE_150,
                ReservationStatus.CHECKED_IN, PaymentStatus.PAID,
                IN, OUT));

        ReservationRead read = api.read(7);
        expect(CREATED, read.createdAt());
        expect(102, read.roomId());
        expect(ReservationStatus.CHECKED_IN, read.reservationStatus());
        check(read.modifiedAt() != null
                        && read.modifiedAt().isAfter(CREATED),
                "수정 시각이 기록되어야 합니다");
    }

    private static void checkoutStatusName() {
        expect("CHECKED_OUT",
                ReservationStatus.valueOf("CHECKED_OUT").name());
    }

    private static void seed(
            ReservationAPI api, int id, int room,
            ReservationStatus status,
            LocalDateTime in, LocalDateTime out) {
        expect(ResultCode.SUCCESS, api.load(
                id, 1, 2, room, 2, PRICE_100,
                status, PaymentStatus.UNPAID,
                CREATED, CREATED, in, out));
    }

    private static Reservation reservation(
            int id, int room, ReservationStatus status,
            LocalDateTime in, LocalDateTime out) {
        return new Reservation(
                id, 1, 2, room, 2, PRICE_100,
                status, PaymentStatus.UNPAID,
                CREATED, CREATED, in, out);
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

    