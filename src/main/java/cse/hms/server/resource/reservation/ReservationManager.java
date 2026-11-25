/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.reservation;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 18.
 */
class ReservationManager {

    private final ReservationHashMap reservationMap = new ReservationHashMap();
    private final Map<Integer, Set<Integer>> roomIdToId = new HashMap<>();
    private final Map<Integer, Set<Integer>> customerIdToId = new HashMap<>();
    private final Map<Integer, Set<Integer>> employeeIdToId = new HashMap<>();
    private final Map<LocalDateTime, Set<Integer>> checkInToId = new TreeMap<>();
    private final Map<LocalDateTime, Set<Integer>> checkOutToId = new TreeMap<>();
    private int nextReservationId;

    ReservationManager(int nextReservationId) {
        this.nextReservationId = nextReservationId;
    }

    int getNextId(){
        return nextReservationId;
    }

    private ResultCode isInvalidRange(BigDecimal price, int guestNumber, LocalDateTime checkIn, LocalDateTime checkOut) {
        if (price == null || checkIn == null || checkOut == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (price.signum() < 0 || guestNumber < 1 || !checkIn.isBefore(checkOut)) {
            return ResultCode.INVALID_RANGE;
        }
        return ResultCode.SUCCESS;
    }
    
    private ReservationRead makeReservationRead(Reservation reservation){
        if(reservation == null){
            return null;
        }
        ReservationRead result = new ReservationRead(reservation.getReservationId(), reservation.getCustomerId(), reservation.getEmployeeId(), reservation.getRoomId(), reservation.getGuestsNumber(), reservation.getCreditNumber(), reservation.getPrice(), reservation.getReservationStatus(), reservation.getPaymentStatus(), reservation.getCreatedAt(), reservation.getModifiedAt(), reservation.getCheckIn(), reservation.getCheckOut(), reservation.getExpectedCheckIn(), reservation.getExpectedCheckOut());
        return result;
    }
    
    private void deleteHashMap(int key,int reservationId, Map<Integer, Set<Integer>> target){
        Set<Integer> ids = target.get(key);
        if(ids != null){
            ids.remove(reservationId);
            
            if(ids.isEmpty()){
                target.remove(key);
            }
        }
    }
    
    private void deleteTreeMap(LocalDateTime key,int reservationId, Map<LocalDateTime, Set<Integer>> target){
        Set<Integer> ids = target.get(key);
        if(ids != null){
            ids.remove(reservationId);
            
            if(ids.isEmpty()){
                target.remove(key);
            }
        }
    }

    ResultCode create(ReservationCreateRecord reservation) {
        if (reservation == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return createReservation(reservation.customerId(), reservation.employeeId(),
                reservation.roomId(), reservation.guestsNumber(), reservation.creditNumber(),
                reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(),
                reservation.checkIn(), reservation.checkOut(), reservation.expectedCheckIn(),
                reservation.expectedCheckOut());
    }

    ResultCode update(int id, ReservationCreateRecord reservation) {
        if (reservation == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return updateReservation(id, reservation.customerId(), reservation.employeeId(),
                reservation.roomId(), reservation.guestsNumber(), reservation.creditNumber(),
                reservation.price(), reservation.reservationStatus(), reservation.paymentStatus(),
                reservation.checkIn(), reservation.checkOut(), reservation.expectedCheckIn(),
                reservation.expectedCheckOut());
    }

    ResultCode load(ReservationRead reservation) {
        if (reservation == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return loadReservation(reservation.reservationId(), reservation.customerId(),
                reservation.employeeId(), reservation.roomId(), reservation.guestsNumber(),
                reservation.creditNumber(), reservation.price(), reservation.reservationStatus(),
                reservation.paymentStatus(), reservation.createdAt(), reservation.modifiedAt(),
                reservation.checkIn(), reservation.checkOut(), reservation.expectedCheckIn(),
                reservation.expectedCheckOut());
    }

    Class<ReservationRead> type() {
        return ReservationRead.class;
    }

    ResultCode createReservation(int customerId, int employeeId, int roomId, int guestsNumber, String creditNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut, LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut) {
        if (ResultCode.SUCCESS != isInvalidRange(price, guestsNumber, checkIn, checkOut)) {
            return isInvalidRange(price, guestsNumber, checkIn, checkOut);
        }
        if (reservationStatus == null || paymentStatus == null || checkIn == null || checkOut == null) {
            return ResultCode.INVALID_REQUEST;
        }
        Reservation reservation = new Reservation(expectedCheckIn, expectedCheckOut, nextReservationId, customerId, employeeId, roomId, guestsNumber, creditNumber, price, reservationStatus, paymentStatus, checkIn, checkOut);
        if (reservationMap.isCrashedReservation(reservation)) {
            return ResultCode.CONFLICT;
        }
        roomIdToId.computeIfAbsent(roomId, key -> new HashSet<>()).add(nextReservationId);
        customerIdToId.computeIfAbsent(customerId, key -> new HashSet<>()).add(nextReservationId);
        employeeIdToId.computeIfAbsent(employeeId, key -> new HashSet<>()).add(nextReservationId);
        checkInToId.computeIfAbsent(checkIn, key -> new HashSet<>()).add(nextReservationId);
        checkOutToId.computeIfAbsent(checkOut, key -> new HashSet<>()).add(nextReservationId);
        reservationMap.putReservation(nextReservationId, reservation);
        nextReservationId++;
        return ResultCode.SUCCESS;
    }

    ResultCode updateReservation(int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, String creditNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime checkIn, LocalDateTime checkOut, LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut) {
        if (ResultCode.SUCCESS != isInvalidRange(price, guestsNumber, checkIn, checkOut)) {
            return isInvalidRange(price, guestsNumber, checkIn, checkOut);
        }
        if (reservationStatus == null || paymentStatus == null || checkIn == null || checkOut == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (reservationMap.getReservation(reservationId) == null) {
            return ResultCode.NOT_FOUND;
        }
        Reservation oldReservation = reservationMap.getReservation(reservationId);
        Reservation reservation = new Reservation(expectedCheckIn, expectedCheckOut, reservationId, customerId, employeeId, roomId, guestsNumber, creditNumber, price, reservationStatus, paymentStatus, oldReservation.getCreatedAt(), checkIn, checkOut);
        if (reservationMap.isCrashedReservation(reservation, oldReservation)) {
            return ResultCode.CONFLICT;
        }
        deleteHashMap(oldReservation.getRoomId(), reservationId, roomIdToId);
        deleteHashMap(oldReservation.getCustomerId(), reservationId, customerIdToId);
        deleteHashMap(oldReservation.getEmployeeId(), reservationId, employeeIdToId);
        deleteTreeMap(oldReservation.getCheckIn(), reservationId, checkInToId);
        deleteTreeMap(oldReservation.getCheckOut(), reservationId, checkOutToId);
        roomIdToId.computeIfAbsent(roomId, key -> new HashSet<>()).add(reservationId);
        customerIdToId.computeIfAbsent(customerId, key -> new HashSet<>()).add(reservationId);
        employeeIdToId.computeIfAbsent(employeeId, key -> new HashSet<>()).add(reservationId);
        checkInToId.computeIfAbsent(checkIn, key -> new HashSet<>()).add(reservationId);
        checkOutToId.computeIfAbsent(checkOut, key -> new HashSet<>()).add(reservationId);
        reservationMap.putReservation(reservationId, reservation);
        return ResultCode.SUCCESS;
    }

    ResultCode loadReservation(int reservationId, int customerId, int employeeId, int roomId, int guestsNumber, String creditNumber, BigDecimal price, ReservationStatus reservationStatus, PaymentStatus paymentStatus, LocalDateTime createdAt, LocalDateTime modifiedAt, LocalDateTime checkIn, LocalDateTime checkOut, LocalDateTime expectedCheckIn, LocalDateTime expectedCheckOut) {
        if (ResultCode.SUCCESS != isInvalidRange(price, guestsNumber, checkIn, checkOut)) {
            return isInvalidRange(price, guestsNumber, checkIn, checkOut);
        }
        if (reservationStatus == null || paymentStatus == null || checkIn == null || checkOut == null || createdAt == null || modifiedAt == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (reservationMap.getReservation(reservationId) != null) {
            return ResultCode.DUPLICATE;
        }
        if (nextReservationId <= reservationId) {
            nextReservationId = reservationId + 1;
        }
        Reservation reservation = new Reservation(expectedCheckIn, expectedCheckOut, reservationId, customerId, employeeId, roomId, guestsNumber, creditNumber, price, reservationStatus, paymentStatus, createdAt, modifiedAt, checkIn, checkOut);
        roomIdToId.computeIfAbsent(roomId, key -> new HashSet<>()).add(reservationId);
        customerIdToId.computeIfAbsent(customerId, key -> new HashSet<>()).add(reservationId);
        employeeIdToId.computeIfAbsent(employeeId, key -> new HashSet<>()).add(reservationId);
        checkInToId.computeIfAbsent(checkIn, key -> new HashSet<>()).add(reservationId);
        checkOutToId.computeIfAbsent(checkOut, key -> new HashSet<>()).add(reservationId);
        reservationMap.putReservation(reservationId, reservation);
        return ResultCode.SUCCESS;
    }

    ResultCode deleteReservation(int reservationId) {
        if (reservationMap.getReservation(reservationId) == null) {
            return ResultCode.NOT_FOUND;
        }
        Reservation reservation = reservationMap.getReservation(reservationId);
        deleteHashMap(reservation.getRoomId(), reservationId, roomIdToId);
        deleteHashMap(reservation.getCustomerId(), reservationId, customerIdToId);
        deleteHashMap(reservation.getEmployeeId(), reservationId, employeeIdToId);
        deleteTreeMap(reservation.getCheckIn(), reservationId, checkInToId);
        deleteTreeMap(reservation.getCheckOut(), reservationId, checkOutToId);
        reservationMap.removeReservation(reservationId);
        return ResultCode.SUCCESS;
    }

    ResultRecord<ReservationRead> read(int reservationId) {
        if (reservationMap.getReservation(reservationId) == null) {
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
        }
        Reservation reservation = reservationMap.getReservation(reservationId);
        ReservationRead readReservation = makeReservationRead(reservation);
        ResultRecord result = new ResultRecord(readReservation);
        return result;
    }

    ResultRecord<List<ReservationRead>> save() {
        List<ReservationRead> reservations = new ArrayList<>();
        for (Reservation reservation : reservationMap.getReservationList()) {
            ReservationRead reservationSave = makeReservationRead(reservation);
            reservations.add(reservationSave);
        }
        ResultRecord result = new ResultRecord(reservations);
        return result;
    }
    
    private ResultRecord<List<ReservationRead>> searchToHashMap(int key, Map<Integer, Set<Integer>> target){
        List<ReservationRead> reservations = new ArrayList<>();
        Set<Integer> ids = target.get(key);
        if(ids == null){
            return new ResultRecord(ResultCode.NOT_FOUND);
        }
        for(int id : ids){
            Reservation reservation = reservationMap.getReservation(id);
            if(reservation == null){
                continue;
            }
            ReservationRead readReservation = makeReservationRead(reservation);
            reservations.add(readReservation);
        }
        ResultRecord result = new ResultRecord(reservations);
        return result;
    }
    
    private ResultRecord<List<ReservationRead>> searchToTreeMap(LocalDateTime key, Map<LocalDateTime, Set<Integer>> target){
        if(key == null){
            return new ResultRecord(ResultCode.INVALID_REQUEST);
        }
        List<ReservationRead> reservations = new ArrayList<>();
        Set<Integer> ids = target.get(key);
        if(ids == null){
            return new ResultRecord(ResultCode.NOT_FOUND);
        }
        for(int id : ids){
            Reservation reservation = reservationMap.getReservation(id);
            if(reservation == null){
                continue;
            }
            ReservationRead readReservation = makeReservationRead(reservation);
            reservations.add(readReservation);
        }
        ResultRecord result = new ResultRecord(reservations);
        return result;
    }
    
    ResultRecord<List<ReservationRead>> searchByRoomId(int roomId){
        return searchToHashMap(roomId, roomIdToId);
    }
    
    ResultRecord<List<ReservationRead>> searchByEmployeeId(int employeeId){
        return searchToHashMap(employeeId, employeeIdToId);
    }
    
    ResultRecord<List<ReservationRead>> searchByCustomerId(int customerId){
        return searchToHashMap(customerId, customerIdToId);
    }
    
    ResultRecord<List<ReservationRead>> searchByCheckIn(LocalDateTime checkIn){
        return searchToTreeMap(checkIn, checkInToId);
    }
    
    ResultRecord<List<ReservationRead>> searchByCheckOut(LocalDateTime checkOut){
        return searchToTreeMap(checkOut, checkOutToId);
    }
}
