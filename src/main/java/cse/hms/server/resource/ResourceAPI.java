/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource;

import cse.hms.server.resource.food.FoodAPI;
import cse.hms.server.resource.iomanager.IOManagerAPI;
import cse.hms.server.resource.policy.PolicyAPI;
import cse.hms.server.resource.reservation.ReservationAPI;
import cse.hms.server.resource.room.RoomAPI;
import cse.hms.server.resource.user.UserAPI;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class ResourceAPI {
    private final UserAPI userapi = new UserAPI();
    private final RoomAPI roomapi = new RoomAPI();
    private final FoodAPI foodapi = new FoodAPI();
    private final ReservationAPI reservationapi = new ReservationAPI();
    private final PolicyAPI policyapi = new PolicyAPI();
    private final IOManagerAPI iomanagerapi = new IOManagerAPI();
    
    
}
