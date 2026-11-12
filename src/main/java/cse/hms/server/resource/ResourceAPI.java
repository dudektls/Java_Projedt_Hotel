/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.resource.customer.CustomerAPI;
import cse.hms.server.resource.food.FoodAPI;
import cse.hms.server.resource.policy.PolicyAPI;
import cse.hms.server.resource.reservation.ReservationAPI;
import cse.hms.server.resource.room.RoomAPI;
import cse.hms.server.resource.employee.EmployeeAPI;
import java.io.IOException;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class ResourceAPI {
    private final EmployeeAPI employeeapi = new EmployeeAPI();
    private final CustomerAPI customerapi = new CustomerAPI();
    private final RoomAPI roomapi = new RoomAPI();
    private final FoodAPI foodapi = new FoodAPI();
    private final ReservationAPI reservationapi = new ReservationAPI();
    private final PolicyAPI policyapi = new PolicyAPI();
    private final DataMoveManager dataMove = new DataMoveManager();
    private final MetaDatas metaData;
    
    ResourceAPI() throws IOException{
        dataMove.load(employeeapi);
        dataMove.load(customerapi);
        //dataMove.load(roomapi);
        //dataMove.load(foodapi);
        dataMove.load(reservationapi);
        metaData = dataMove.loadMetaData();
    }

    public EmployeeAPI getEmployeeapi() {
        return employeeapi;
    }

    public CustomerAPI getCustomerapi() {
        return customerapi;
    }

    /* public RoomAPI getRoomapi() {
        return roomapi;
    }

    public FoodAPI getFoodapi() {
        return foodapi;
    } */

    public ReservationAPI getReservationapi() {
        return reservationapi;
    }

    public PolicyAPI getPolicyapi() {
        return policyapi;
    }

}
