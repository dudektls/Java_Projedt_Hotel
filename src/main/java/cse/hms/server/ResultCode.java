/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package cse.hms.server;

/**
 *
 * @author namgyumo
 */
public enum ResultCode {
    /** 조회 변경이 정상적으로 완료됨 */
    SUCCESS,
    
    /** JSON 오류, 필수값 누락, 지원하지 않는 명령, 값, 형식 오류 */
    INVALID_REQUEST,
    
    /** 로그인하지 않았거나 세션이 만료됨 */
    UNAUTHENTICATED,
    
    /** 로그인 정보가 일치하지 않거나 계정을 사용할 수 없음 */    
    AUTHENTICATION_FAILED,
    
    /** 로그인은 했지만 해당 작업 권한이 없음 */
    FORBIDDEN,
    
    /** 요청한 고객, 객실 예약, 주문 등 대상이 없음 */
    NOT_FOUND,
    
    /** 고유해야 하는 값이나 객체가 이미 존재함 */
    DUPLICATE,
    
    /** 날짜, 순서, 인원수, 금액 등이 허용 범위를 벗어남 */
    INVALID_RANGE,
    
    /** 예약 겹침, 이미 처리됨, 사용 중 삭제 등 현재 상태와 충돌 */
    CONFLICT,
    
    /** 파일 저장이나 복구가 실패함 */
    STORAGE_ERROR,
    
    /** 예상하지 못한 내부 오류 */
    INTERNAL_ERROR
}
