package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.Set;

/** 화면에 표시할 업무명, 필드명, 상태값을 한글로 바꾼다. */
final class HotelText {
    private HotelText() { }

    static String group(String path) {
        if (path.startsWith("customer.")) return "고객";
        if (path.startsWith("employee.")) return "직원";
        if (path.startsWith("reservation.")) return "예약·투숙";
        if (path.startsWith("room.")) return "객실";
        if (path.startsWith("food.")) return "식음";
        if (path.startsWith("bill.")) return "청구";
        if (path.startsWith("report.")) return "보고서";
        return "운영 설정";
    }

    static String groupDescription(String group) {
        return switch (group) {
            case "고객" -> "고객을 찾고 등록한 뒤 예약으로 이어가세요.";
            case "예약·투숙" -> "예약 등록부터 체크인과 체크아웃까지 처리합니다.";
            case "객실" -> "빈 객실을 확인하고 객실 정보를 관리합니다.";
            case "식음" -> "메뉴와 음식 주문을 관리합니다.";
            case "청구" -> "숙박·식음 청구서를 확인하고 정산합니다.";
            case "직원" -> "직원 계정과 권한을 관리합니다.";
            case "보고서" -> "객실 이용과 매출 현황을 확인합니다.";
            default -> "운영 정책과 데이터 저장을 관리합니다.";
        };
    }

    static String field(String path, String key) {
        String leaf = key.substring(key.lastIndexOf('.') + 1);
        String label = switch (leaf) {
            case "id" -> idLabel(path);
            case "customerId" -> "고객 번호";
            case "employeeId" -> "직원 번호";
            case "reservationId" -> "예약 번호";
            case "roomId" -> "객실 번호";
            case "roomNumber" -> "객실 호수";
            case "name" -> "이름";
            case "lastName" -> "성";
            case "phoneNumber" -> "전화번호";
            case "address" -> "주소";
            case "loginId" -> "로그인 아이디";
            case "lowPassword" -> "새 비밀번호";
            case "role", "isManager" -> "직원 권한";
            case "guestsNumber" -> "투숙 인원";
            case "creditNumber" -> "카드 번호";
            case "expectedCheckIn" -> "체크인 예정";
            case "expectedCheckOut" -> "체크아웃 예정";
            case "checkIn" -> "체크인 일시";
            case "checkOut" -> "체크아웃 일시";
            case "createdAt" -> "등록 일시";
            case "modifiedAt" -> "수정 일시";
            case "items", "lines" -> "항목";
            case "foodOrderIds" -> "음식 주문 번호";
            case "value" -> searchLabel(path);
            case "from" -> "시작일";
            case "to" -> "종료일";
            case "reservationStatus" -> "예약 상태";
            case "paymentStatus" -> "결제 상태";
            case "status" -> "주문 상태";
            case "paymentType" -> "결제 방식";
            case "serviceType" -> "서비스 방식";
            case "billType" -> "청구 종류";
            case "mealType" -> "식사 구분";
            case "defaultRate" -> "기본 객실 요금";
            case "rate" -> "객실 요금";
            case "rateChangeReason" -> "요금 변경 사유";
            case "defaultPrice" -> "기본 가격";
            case "price" -> "가격";
            case "priceChangeReason" -> "가격 변경 사유";
            case "paidAmount" -> "결제 금액";
            case "totalAmount" -> "총 금액";
            case "dueAmount" -> "남은 금액";
            case "serviceAt" -> "서비스 일시";
            case "occupied" -> "객실 사용 여부";
            case "available" -> "판매 가능 여부";
            case "autoCancelTime" -> "자동 취소 시각";
            case "lateCheckOutTime" -> "늦은 체크아웃 기준";
            case "guaranteedPaymentTime" -> "보장 예약 결제 시각";
            case "lateCheckOutExtraNights" -> "추가 숙박 일수";
            default -> leaf;
        };
        return label;
    }

    private static String idLabel(String path) {
        if (path.startsWith("customer.")) return "고객 번호";
        if (path.startsWith("employee.")) return "직원 번호";
        if (path.startsWith("room.")) return path.equals("room.search.number") ? "객실 호수" : "객실 번호";
        if (path.startsWith("reservation.")) return "예약 번호";
        if (path.startsWith("food.order.")) return "주문 번호";
        if (path.startsWith("food.")) return "메뉴 번호";
        if (path.equals("bill.create.meal")) return "주문 번호";
        if (path.equals("bill.create.checkout")) return "예약 번호";
        if (path.startsWith("bill.")) return "청구서 번호";
        return "번호";
    }

    private static String searchLabel(String path) {
        if (path.endsWith("lastName")) return "성";
        if (path.endsWith(".name")) return "이름";
        if (path.endsWith(".phone")) return "전화번호";
        return "검색어";
    }

    private static final Map<String, String> CODES = Map.ofEntries(
            Map.entry("RESERVED", "예약 완료"), Map.entry("CHECKED_IN", "체크인 완료"),
            Map.entry("CHECKED_OUT", "체크아웃 완료"), Map.entry("CANCELED", "취소"),
            Map.entry("SERVED", "제공 완료"), Map.entry("UNPAID", "미결제"),
            Map.entry("PAID", "결제 완료"), Map.entry("REFUNDED", "환불 완료"),
            Map.entry("UNDECIDED", "미정"), Map.entry("ROOM_CHARGE", "객실 청구"),
            Map.entry("PREPAID", "선결제"), Map.entry("CASH", "현금"),
            Map.entry("CREDIT", "카드"), Map.entry("CHECK", "수표"),
            Map.entry("RESTAURANT", "식당"), Map.entry("ROOM_SERVICE", "룸서비스"),
            Map.entry("CHECKOUT", "체크아웃 청구"), Map.entry("MEAL", "식음 청구"),
            Map.entry("BREAKFAST", "아침"), Map.entry("LUNCH", "점심"),
            Map.entry("DINNER", "저녁"));

    static String value(String key, JsonNode value) {
        if (value == null || value.isNull() || value.isMissingNode()) return "—";
        if (value.isBoolean()) {
            return switch (key) {
                case "role", "isManager" -> value.asBoolean() ? "관리자" : "직원";
                case "occupied" -> value.asBoolean() ? "사용 중" : "비어 있음";
                case "available" -> value.asBoolean() ? "판매 가능" : "판매 중지";
                default -> value.asBoolean() ? "예" : "아니요";
            };
        }
        if (value.isNumber()) {
            if (key.equals("id") || key.endsWith("Id") || key.equals("roomNumber")) {
                return value.asText();
            }
            return new DecimalFormat("#,##0.##").format(new BigDecimal(value.asText()));
        }
        if (value.isTextual()) {
            String raw = value.asText();
            if (Set.of("reservationStatus", "paymentStatus", "status", "paymentType",
                    "serviceType", "billType", "mealType").contains(key)) {
                if (key.equals("status") && raw.equals("RESERVED")) return "주문 예약";
                return CODES.getOrDefault(raw, raw);
            }
            return raw.matches("\\d{4}-\\d{2}-\\d{2}T.*") ? raw.replace('T', ' ') : raw;
        }
        if (value.isArray()) return value.size() + "개 항목";
        return "상세 정보";
    }
}
