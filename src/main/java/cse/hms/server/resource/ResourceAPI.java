package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import cse.hms.server.resource.bills.BillsAPI;
import cse.hms.server.resource.customer.CustomerAPI;
import cse.hms.server.resource.employee.EmployeeAPI;
import cse.hms.server.resource.food.FoodAPI;
import cse.hms.server.resource.food.OrderCreateRecord;
import cse.hms.server.resource.policy.PolicyAPI;
import cse.hms.server.resource.reservation.ReservationAPI;
import cse.hms.server.resource.room.RoomAPI;
import java.io.IOException;
import java.nio.file.Path;

/** 여러 리소스를 사용하는 업무의 진입점. 구현은 ResourceManager에 위임한다. */
public class ResourceAPI {
    private final ResourceManager manager;

    public ResourceAPI() throws IOException {
        manager = new ResourceManager();
    }

    public ResourceAPI(Path directory, Path keyDirectory, Path envPath) throws IOException {
        manager = new ResourceManager(directory, keyDirectory, envPath);
    }

    ResourceAPI(DataMoveManager dataMove) throws IOException {
        manager = new ResourceManager(dataMove);
    }

    public EmployeeAPI getEmployeeapi() {
        return manager.getEmployeeapi();
    }

    public CustomerAPI getCustomerapi() {
        return manager.getCustomerapi();
    }

    public RoomAPI getRoomapi() {
        return manager.getRoomapi();
    }

    public FoodAPI getFoodapi() {
        return manager.getFoodapi();
    }

    public BillsAPI getBillsapi() {
        return manager.getBillsapi();
    }

    public ReservationAPI getReservationapi() {
        return manager.getReservationapi();
    }

    public PolicyAPI getPolicyapi() {
        return manager.getPolicyapi();
    }

    public ResultCode checkIn(int reservationId) {
        return manager.checkIn(reservationId);
    }

    public ResultCode checkOut(int reservationId) {
        return manager.checkOut(reservationId);
    }

    public ResultCode createFoodOrder(OrderCreateRecord order) {
        return manager.createFoodOrder(order);
    }

    public ResultCode updateFoodOrder(int orderId, OrderCreateRecord order) {
        return manager.updateFoodOrder(orderId, order);
    }

    public ResultCode createMealBill(int orderId) {
        return manager.createMealBill(orderId);
    }

    public ResultCode createCheckoutBill(int reservationId) {
        return manager.createCheckoutBill(reservationId);
    }

    public MetaDatas getMetaData() {
        return manager.getMetaData();
    }

    public ResultCode save() throws IOException {
        return manager.save();
    }
}