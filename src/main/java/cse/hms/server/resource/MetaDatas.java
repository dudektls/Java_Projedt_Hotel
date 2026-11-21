/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 *
 * @author namgyumo
 */
public record MetaDatas(
    @JsonAlias("UserNextId")
    int employeeNextId,
    int customerNextId,
    @JsonAlias("ReservationNextId")
    int reservationNextId,
    @JsonAlias("RoomNextId")
    int roomNextId,
    @JsonAlias("FoodNextId")
    int foodNextId,
    int foodOrderNextId,
    int billsNextId
) {
    public MetaDatas {
        if(employeeNextId < 0 || customerNextId < 0 || reservationNextId < 0
                || roomNextId < 0 || foodNextId < 0 || foodOrderNextId < 0 || billsNextId < 0){
            throw new IllegalArgumentException("nextId cannot be negative");
        }
    }

    public MetaDatas(int employeeNextId, int customerNextId, int reservationNextId,
            int roomNextId, int foodNextId, int billsNextId){
        this(employeeNextId, customerNextId, reservationNextId, roomNextId, foodNextId, 0, billsNextId);
    }
}
