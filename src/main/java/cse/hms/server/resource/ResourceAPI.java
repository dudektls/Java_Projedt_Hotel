/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.bills.BillsAPI;
import cse.hms.server.resource.bills.BillCreateRecord;
import cse.hms.server.resource.bills.BillLine;
import cse.hms.server.resource.bills.BillRead;
import cse.hms.server.resource.bills.BillType;
import cse.hms.server.resource.customer.CustomerAPI;
import cse.hms.server.resource.food.FoodAPI;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.food.OrderLine;
import cse.hms.server.resource.food.OrderRead;
import cse.hms.server.resource.food.OrderStatus;
import cse.hms.server.resource.food.PaymentType;
import cse.hms.server.resource.food.ServiceType;
import cse.hms.server.resource.iomanager.IOManagerAPI;
import cse.hms.server.resource.policy.PolicyAPI;
import cse.hms.server.resource.reservation.ReservationAPI;
import cse.hms.server.resource.reservation.ReservationCreateRecord;
import cse.hms.server.resource.reservation.ReservationRead;
import cse.hms.server.resource.reservation.ReservationStatus;
import cse.hms.server.resource.reservation.PaymentStatus;
import cse.hms.server.resource.room.RoomAPI;
import cse.hms.server.resource.room.RoomRead;
import cse.hms.server.resource.employee.EmployeeAPI;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class ResourceAPI {
    private final EmployeeAPI employeeapi;
    private final CustomerAPI customerapi;
    private final RoomAPI roomapi;
    private final FoodAPI foodapi;
    private final ReservationAPI reservationapi;
    private final BillsAPI billsapi;
    private final PolicyAPI policyapi = new PolicyAPI();
    private final DataMoveManager dataMove;
    private final MetaDatas metaData;
    
    public ResourceAPI() throws IOException{
        this(new DataMoveManager());
    }

    public ResourceAPI(Path directory, Path keyDirectory, Path envPath) throws IOException{
        this(new DataMoveManager(new IOManagerAPI(directory, keyDirectory, envPath)));
    }

    ResourceAPI(DataMoveManager dataMove) throws IOException{
        this.dataMove = dataMove;
        MetaDatas loadedMetaData = dataMove.loadMetaData();
        metaData = loadedMetaData == null ? new MetaDatas(0, 0, 0, 0, 0, 0) : loadedMetaData;
        byte[] passwordKey = dataMove.loadPasswordKey();
        boolean newPasswordKey = passwordKey == null;
        if(newPasswordKey){
            passwordKey = new byte[32];
            new SecureRandom().nextBytes(passwordKey);
        }
        employeeapi = new EmployeeAPI(passwordKey, metaData.employeeNextId());
        customerapi = new CustomerAPI(metaData.customerNextId());
        reservationapi = new ReservationAPI(metaData.reservationNextId());
        roomapi = new RoomAPI(metaData.roomNextId());
        foodapi = new FoodAPI(metaData.foodNextId(), metaData.foodOrderNextId());
        billsapi = new BillsAPI(metaData.billsNextId());
        ResultCode result = dataMove.load(employeeapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("직원 데이터 로드 실패: " + result);
        }
        if(newPasswordKey){
            if(employeeapi.hasKeyedPasswords()){
                throw new IOException("기존 직원 비밀번호 키가 없습니다");
            }
            result = dataMove.savePasswordKey(passwordKey);
            if(result != ResultCode.SUCCESS){
                throw new IOException("직원 비밀번호 키 저장 실패: " + result);
            }
        }
        result = dataMove.load(customerapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("고객 데이터 로드 실패: " + result);
        }
        result = dataMove.load(roomapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("객실 데이터 로드 실패: " + result);
        }
        result = dataMove.load(foodapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("음식 메뉴 로드 실패: " + result);
        }
        result = dataMove.load(reservationapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("예약 데이터 로드 실패: " + result);
        }
        result = dataMove.loadOrders(foodapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("음식 주문 로드 실패: " + result);
        }
        result = dataMove.load(billsapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("영수증 데이터 로드 실패: " + result);
        }
        result = dataMove.loadPolicy(policyapi);
        if(result != ResultCode.SUCCESS){
            throw new IOException("정책 데이터 로드 실패: " + result);
        }
    }

    public EmployeeAPI getEmployeeapi() {
        return employeeapi;
    }

    public CustomerAPI getCustomerapi() {
        return customerapi;
    }

    public RoomAPI getRoomapi() {
        return roomapi;
    }

    public FoodAPI getFoodapi() {
        return foodapi;
    }

    public BillsAPI getBillsapi() {
        return billsapi;
    }

    private ReservationCreateRecord changeStatus(ReservationRead reservation,
            ReservationStatus status){
        return new ReservationCreateRecord(reservation.customerId(), reservation.employeeId(),
                reservation.roomId(), reservation.guestsNumber(), reservation.creditNumber(),
                reservation.price(), status, reservation.paymentStatus(), reservation.checkIn(),
                reservation.checkOut(), reservation.expectedCheckIn(), reservation.expectedCheckOut());
    }

    public ResultCode checkIn(int reservationId){
        ResultRecord<ReservationRead> reservationResult = reservationapi.read(reservationId);
        if(!reservationResult.isSuccess()){
            return reservationResult.code();
        }
        ReservationRead reservation = reservationResult.object();
        if(reservation.reservationStatus() != ReservationStatus.RESERVED){
            return ResultCode.CONFLICT;
        }
        ResultRecord<RoomRead> roomResult = roomapi.read(reservation.roomId());
        if(!roomResult.isSuccess()){
            return roomResult.code();
        }
        if(roomResult.object().occupied()){
            return ResultCode.CONFLICT;
        }
        ResultCode result = reservationapi.update(reservationId,
                changeStatus(reservation, ReservationStatus.CHECKED_IN));
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = roomapi.setOccupied(reservation.roomId(), true);
        if(result != ResultCode.SUCCESS){
            ResultCode rollback = reservationapi.update(reservationId,
                    changeStatus(reservation, ReservationStatus.RESERVED));
            if(rollback != ResultCode.SUCCESS){
                return ResultCode.INTERNAL_ERROR;
            }
        }
        return result;
    }

    public ResultCode checkOut(int reservationId){
        ResultRecord<ReservationRead> reservationResult = reservationapi.read(reservationId);
        if(!reservationResult.isSuccess()){
            return reservationResult.code();
        }
        ReservationRead reservation = reservationResult.object();
        if(reservation.reservationStatus() != ReservationStatus.CHECKED_IN){
            return ResultCode.CONFLICT;
        }
        ResultRecord<RoomRead> roomResult = roomapi.read(reservation.roomId());
        if(!roomResult.isSuccess()){
            return roomResult.code();
        }
        if(!roomResult.object().occupied()){
            return ResultCode.CONFLICT;
        }
        ResultRecord<BillCreateRecord> billResult = makeCheckoutBill(reservation);
        if(!billResult.isSuccess()){
            return billResult.code();
        }
        BillRead existingBill = null;
        ResultRecord<List<BillRead>> billsResult = billsapi.searchByReservationId(reservationId);
        if(billsResult.isSuccess()){
            for(BillRead bill : billsResult.object()){
                if(bill.billType() == BillType.CHECKOUT){
                    existingBill = bill;
                    break;
                }
            }
        } else if(billsResult.code() != ResultCode.NOT_FOUND){
            return billsResult.code();
        }
        if(existingBill != null
                && (!Objects.equals(existingBill.foodOrderIds(), billResult.object().foodOrderIds())
                || !Objects.equals(existingBill.lines(), billResult.object().lines())
                || !Objects.equals(existingBill.roomId(), billResult.object().roomId())
                || !Objects.equals(existingBill.customerId(), billResult.object().customerId()))){
            return ResultCode.CONFLICT;
        }
        ResultCode result = reservationapi.update(reservationId,
                changeStatus(reservation, ReservationStatus.CHECKED_OUT));
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = roomapi.setOccupied(reservation.roomId(), false);
        if(result != ResultCode.SUCCESS){
            ResultCode rollback = reservationapi.update(reservationId,
                    changeStatus(reservation, ReservationStatus.CHECKED_IN));
            if(rollback != ResultCode.SUCCESS){
                return ResultCode.INTERNAL_ERROR;
            }
            return result;
        }
        result = existingBill == null ? billsapi.create(billResult.object()) : ResultCode.SUCCESS;
        if(result != ResultCode.SUCCESS){
            ResultCode roomRollback = roomapi.setOccupied(reservation.roomId(), true);
            ResultCode reservationRollback = reservationapi.update(reservationId,
                    changeStatus(reservation, ReservationStatus.CHECKED_IN));
            if(roomRollback != ResultCode.SUCCESS || reservationRollback != ResultCode.SUCCESS){
                return ResultCode.INTERNAL_ERROR;
            }
        }
        return result;
    }

    private ResultCode validateFoodOrder(OrderCreateRecord order){
        if(order == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(order.reservationId() != null){
            ResultRecord<ReservationRead> reservationResult = reservationapi.read(order.reservationId());
            if(!reservationResult.isSuccess()){
                return reservationResult.code();
            }
            ReservationRead reservation = reservationResult.object();
            if(order.roomId() == null || reservation.roomId() != order.roomId()){
                return ResultCode.CONFLICT;
            }
            if(order.status() == OrderStatus.SERVED
                    && (order.serviceType() == ServiceType.ROOM_SERVICE
                    || order.paymentType() == PaymentType.ROOM_CHARGE)
                    && reservation.reservationStatus() != ReservationStatus.CHECKED_IN){
                return ResultCode.CONFLICT;
            }
            ResultRecord<RoomRead> roomResult = roomapi.read(order.roomId());
            if(!roomResult.isSuccess()){
                return roomResult.code();
            }
            if(order.status() == OrderStatus.SERVED
                    && order.paymentType() == PaymentType.ROOM_CHARGE
                    && !roomResult.object().occupied()){
                return ResultCode.CONFLICT;
            }
        }
        return ResultCode.SUCCESS;
    }

    public ResultCode createFoodOrder(OrderCreateRecord order){
        ResultCode result = validateFoodOrder(order);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        return foodapi.createOrder(order);
    }

    public ResultCode updateFoodOrder(int orderId, OrderCreateRecord order){
        ResultRecord<OrderRead> oldOrder = foodapi.readOrder(orderId);
        if(!oldOrder.isSuccess()){
            return oldOrder.code();
        }
        ResultCode result = validateFoodOrder(order);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        return foodapi.updateOrder(orderId, order);
    }

    public ResultCode createMealBill(int orderId){
        ResultRecord<OrderRead> orderResult = foodapi.readOrder(orderId);
        if(!orderResult.isSuccess()){
            return orderResult.code();
        }
        OrderRead order = orderResult.object();
        if(order.status() != OrderStatus.SERVED
                || order.paymentType() == PaymentType.ROOM_CHARGE){
            return ResultCode.CONFLICT;
        }
        cse.hms.server.resource.bills.PaymentType paymentType = null;
        if(order.paymentType() == PaymentType.CASH){
            paymentType = cse.hms.server.resource.bills.PaymentType.CASH;
        } else if(order.paymentType() == PaymentType.CREDIT){
            paymentType = cse.hms.server.resource.bills.PaymentType.CREDIT;
        } else if(order.paymentType() == PaymentType.CHECK){
            paymentType = cse.hms.server.resource.bills.PaymentType.CHECK;
        }
        if(paymentType == null){
            return ResultCode.CONFLICT;
        }
        Integer customerId = null;
        if(order.reservationId() != null){
            ResultRecord<ReservationRead> reservationResult = reservationapi.read(order.reservationId());
            if(!reservationResult.isSuccess()){
                return reservationResult.code();
            }
            customerId = reservationResult.object().customerId();
        }
        List<BillLine> lines = new ArrayList<>();
        for(OrderLine line : order.lines()){
            lines.add(new BillLine(line.name(), line.unitPrice(), line.quantity()));
        }
        return billsapi.create(new BillCreateRecord(BillType.MEAL,
                order.reservationId(), customerId, order.roomId(), List.of(order.id()),
                lines, paymentType, order.paidAmount()));
    }

    private ResultRecord<BillCreateRecord> makeCheckoutBill(ReservationRead reservation){
        ResultRecord<RoomRead> roomResult = roomapi.read(reservation.roomId());
        if(!roomResult.isSuccess()){
            return new ResultRecord<>(roomResult.code());
        }
        List<BillLine> lines = new ArrayList<>();
        lines.add(new BillLine("객실 " + roomResult.object().roomNumber(),
                reservation.price(), 1));
        List<Integer> orderIds = new ArrayList<>();
        ResultRecord<List<OrderRead>> ordersResult = foodapi.saveOrders();
        if(!ordersResult.isSuccess()){
            return new ResultRecord<>(ordersResult.code());
        }
        for(OrderRead order : ordersResult.object()){
            if(order.reservationId() != null
                    && order.reservationId() == reservation.reservationId()
                    && order.status() == OrderStatus.SERVED
                    && order.paymentType() == PaymentType.ROOM_CHARGE){
                if(order.roomId() == null || order.roomId() != reservation.roomId()){
                    return new ResultRecord<>(ResultCode.CONFLICT);
                }
                orderIds.add(order.id());
                for(OrderLine line : order.lines()){
                    lines.add(new BillLine(line.name(), line.unitPrice(), line.quantity()));
                }
            }
        }
        boolean prepaid = reservation.paymentStatus() == PaymentStatus.PAID;
        BillCreateRecord bill = new BillCreateRecord(BillType.CHECKOUT,
                reservation.reservationId(), reservation.customerId(), reservation.roomId(),
                orderIds, lines,
                prepaid ? cse.hms.server.resource.bills.PaymentType.PREPAID
                        : cse.hms.server.resource.bills.PaymentType.UNPAID,
                prepaid ? reservation.price() : BigDecimal.ZERO);
        return new ResultRecord<>(bill);
    }

    public ResultCode createCheckoutBill(int reservationId){
        ResultRecord<ReservationRead> reservationResult = reservationapi.read(reservationId);
        if(!reservationResult.isSuccess()){
            return reservationResult.code();
        }
        ReservationRead reservation = reservationResult.object();
        if(reservation.reservationStatus() != ReservationStatus.CHECKED_IN
                && reservation.reservationStatus() != ReservationStatus.CHECKED_OUT){
            return ResultCode.CONFLICT;
        }
        ResultRecord<BillCreateRecord> billResult = makeCheckoutBill(reservation);
        if(!billResult.isSuccess()){
            return billResult.code();
        }
        return billsapi.create(billResult.object());
    }

    public ReservationAPI getReservationapi() {
        return reservationapi;
    }

    public PolicyAPI getPolicyapi() {
        return policyapi;
    }

    public MetaDatas getMetaData(){
        return new MetaDatas(employeeapi.getNextId(), customerapi.getNextId(), reservationapi.getNextId(),
                roomapi.getNextId(), foodapi.getNextId(), foodapi.getNextOrderId(), billsapi.getNextId());
    }

    public ResultCode save() throws IOException{
        ResultCode result = dataMove.save(employeeapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.save(customerapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.save(roomapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.save(foodapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.save(reservationapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.saveOrders(foodapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.save(billsapi);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        result = dataMove.save(policyapi.read());
        if(result != ResultCode.SUCCESS){
            return result;
        }
        return dataMove.save(getMetaData());
    }

}
