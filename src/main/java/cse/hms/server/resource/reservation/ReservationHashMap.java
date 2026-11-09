/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.reservation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 18.
 */
class ReservationHashMap {

    private final Map<Integer, Reservation> reservationMap = new HashMap<>();

    void putReservation(int id, Reservation reservation) {
        reservationMap.put(id, reservation);
    }

    void removeReservation(int id) {
        reservationMap.remove(id);
    }

    Reservation getReservation(int id) {
        return reservationMap.get(id);
    }
    
    List<Reservation> getReservationList(){
        List<Reservation> reservations = new ArrayList<>();
        for(Reservation reservation : reservationMap.values()){
            reservations.add(reservation);
        }
        return reservations;
    }

    boolean isCrashedReservation(Reservation newReservation) {
        for (Reservation reservation : reservationMap.values()) {

            // 같은 객실인지 확인
            boolean isSameRoom = reservation.getRoomId() == newReservation.getRoomId();

            // 예약 시간이 겹치는지 확인
            boolean isSameTime = reservation.getCheckIn().isBefore(newReservation.getCheckOut())
                    && newReservation.getCheckIn().isBefore(reservation.getCheckOut());

            // 취소된 예약인지 확인
            boolean isActive = reservation.getReservationStatus() != ReservationStatus.CANCELED;

            // 동일 예약인지 확인 (수정 시 자기 자신 제외)
            boolean isDifferentReservation = reservation.getReservationId() != newReservation.getReservationId();

            if (isSameRoom && isSameTime && isActive && isDifferentReservation) {
                return true;
            }
        }
        return false;
    }
    
    boolean isCrashedReservation(Reservation newReservation, Reservation exception) {
        for (Reservation reservation : reservationMap.values()) {
            if(reservation == exception){
                continue;
            }
            // 같은 객실인지 확인
            boolean isSameRoom = reservation.getRoomId() == newReservation.getRoomId();

            // 예약 시간이 겹치는지 확인
            boolean isSameTime = reservation.getCheckIn().isBefore(newReservation.getCheckOut())
                    && newReservation.getCheckIn().isBefore(reservation.getCheckOut());

            // 취소된 예약인지 확인
            boolean isActive = reservation.getReservationStatus() != ReservationStatus.CANCELED;

            // 동일 예약인지 확인 (수정 시 자기 자신 제외)
            boolean isDifferentReservation = reservation.getReservationId() != newReservation.getReservationId();

            if (isSameRoom && isSameTime && isActive && isDifferentReservation) {
                return true;
            }
        }
        return false;
    }
}
